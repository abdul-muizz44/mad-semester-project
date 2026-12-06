package com.example.borrowbuddy.marketplace;

import android.content.ContentResolver;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.ImageDecoder;
import android.net.Uri;
import android.os.Build;
import android.provider.OpenableColumns;

import com.google.firebase.firestore.Blob;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;

public final class ChatAttachment {
    public static final String IMAGE = "image";
    public static final String LOCATION = "location";
    public static final String PDF = "pdf";
    private static final int MAX_BYTES = 600 * 1024;
    private static final int IMAGE_EDGE = 1200;

    public final String type;
    public final Blob payload;
    public final String filename;

    private ChatAttachment(String type, Blob payload, String filename) {
        this.type = type;
        this.payload = payload;
        this.filename = filename;
    }

    public static ChatAttachment image(ContentResolver resolver, Uri uri) throws IOException {
        Bitmap bitmap = decodeImage(resolver, uri);
        try {
            ByteArrayOutputStream encoded = new ByteArrayOutputStream();
            for (int quality = 85; quality >= 25; quality -= 15) {
                encoded.reset();
                if (!bitmap.compress(Bitmap.CompressFormat.JPEG, quality, encoded)) break;
                if (encoded.size() <= MAX_BYTES) {
                    return new ChatAttachment(IMAGE, Blob.fromBytes(encoded.toByteArray()), null);
                }
            }
            throw new IOException("This image could not be compressed. Choose a smaller image.");
        } finally {
            bitmap.recycle();
        }
    }

    public static ChatAttachment pdf(ContentResolver resolver, Uri uri) throws IOException {
        byte[] bytes;
        try (InputStream input = resolver.openInputStream(uri);
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            if (input == null) throw new IOException("Could not open this PDF.");
            byte[] chunk = new byte[8192];
            int count;
            while ((count = input.read(chunk)) != -1) {
                if (output.size() + count > MAX_BYTES) {
                    throw new IOException("Choose a PDF up to 600 KB.");
                }
                output.write(chunk, 0, count);
            }
            bytes = output.toByteArray();
        }
        if (bytes.length < 5 || bytes[0] != '%' || bytes[1] != 'P'
                || bytes[2] != 'D' || bytes[3] != 'F' || bytes[4] != '-') {
            throw new IOException("Choose a valid PDF file.");
        }
        return new ChatAttachment(PDF, Blob.fromBytes(bytes), pdfName(displayName(resolver, uri)));
    }

    public String label() {
        switch (type) {
            case IMAGE: return "Photo attached";
            default: return filename;
        }
    }

    public static String pdfName(String name) {
        if (name == null) return "Attachment.pdf";
        String clean = name.replaceAll("[\\\\/\\p{Cntrl}]", "_").trim();
        if (clean.toLowerCase(Locale.ROOT).endsWith(".pdf")) {
            clean = clean.substring(0, clean.length() - 4);
        }
        if (clean.isEmpty()) return "Attachment.pdf";
        // Bound the UTF-8 byte length as well as the displayed filename.
        int end = clean.offsetByCodePoints(0, Math.min(clean.codePointCount(0, clean.length()), 28));
        return clean.substring(0, end) + ".pdf";
    }

    private static String displayName(ContentResolver resolver, Uri uri) {
        try (Cursor cursor = resolver.query(uri, new String[]{OpenableColumns.DISPLAY_NAME}, null, null, null)) {
            return cursor != null && cursor.moveToFirst() ? cursor.getString(0) : null;
        }
    }

    private static Bitmap decodeImage(ContentResolver resolver, Uri uri) throws IOException {
        if (Build.VERSION.SDK_INT >= 28) {
            return ImageDecoder.decodeBitmap(ImageDecoder.createSource(resolver, uri),
                    (decoder, info, source) -> {
                        decoder.setAllocator(ImageDecoder.ALLOCATOR_SOFTWARE);
                        int width = info.getSize().getWidth();
                        int height = info.getSize().getHeight();
                        double scale = Math.min(1.0, (double) IMAGE_EDGE / Math.max(width, height));
                        decoder.setTargetSize(Math.max(1, (int) (width * scale)),
                                Math.max(1, (int) (height * scale)));
                    });
        }
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        try (InputStream input = resolver.openInputStream(uri)) {
            BitmapFactory.decodeStream(input, null, options);
        }
        options.inJustDecodeBounds = false;
        options.inSampleSize = 1;
        while (Math.max(options.outWidth, options.outHeight) / options.inSampleSize > IMAGE_EDGE) {
            options.inSampleSize *= 2;
        }
        try (InputStream input = resolver.openInputStream(uri)) {
            Bitmap bitmap = BitmapFactory.decodeStream(input, null, options);
            if (bitmap == null) throw new IOException("Could not open this image.");
            return bitmap;
        }
    }
}
