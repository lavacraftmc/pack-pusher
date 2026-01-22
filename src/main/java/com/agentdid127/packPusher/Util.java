package com.agentdid127.packPusher;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class Util {

    public static String getRemoteFileSha1(String fileUrl) throws IOException, NoSuchAlgorithmException {
        MessageDigest digest = MessageDigest.getInstance("SHA-1");
        // Use a buffered input stream for efficient reading
        try (InputStream inputStream = new URI(fileUrl).toURL().openStream();
             BufferedInputStream bis = new BufferedInputStream(inputStream)) {

            byte[] buffer = new byte[8192];
            int bytesRead;

            // Read the file data in chunks and update the digest
            while ((bytesRead = bis.read(buffer)) != -1) {
                digest.update(buffer, 0, bytesRead);
            }
        } catch (URISyntaxException e) {
            throw new RuntimeException(e);
        }

        // Get the hash bytes
        byte[] hashBytes = digest.digest();

        // Convert the hash bytes to a hexadecimal string
        StringBuilder hexString = new StringBuilder();
        for (byte b : hashBytes) {
            // Convert byte to an unsigned int value using bitwise AND operation
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) {
                hexString.append('0');
            }
            hexString.append(hex);
        }

        return hexString.toString();
    }

}
