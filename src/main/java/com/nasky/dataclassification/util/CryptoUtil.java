package com.nasky.dataclassification.util;

import javax.crypto.*;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.*;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Arrays;
import java.util.Base64;

public class CryptoUtil {

    static private int key = 70;

    static private Base64.Encoder encoder = Base64.getEncoder();
    static SecureRandom srandom = new SecureRandom();

    public static void xorImage(String filepath) throws IOException {

        FileInputStream fis = new FileInputStream(filepath);

        byte data[] = new byte[fis.available()];

        fis.read(data);
        int i = 0;

        for (byte b : data) {
            data[i] = (byte) (b ^ key);
            i++;
        }

        FileOutputStream fos = new FileOutputStream(filepath);
        fos.write(data);

        fos.close();
        fis.close();

    }

    private static void processFile(Cipher ci, InputStream in, OutputStream out)
            throws IllegalBlockSizeException, BadPaddingException, IOException {
        byte[] ibuf = new byte[1024];
        int len;
        while ((len = in.read(ibuf)) != -1) {
            byte[] obuf = ci.update(ibuf, 0, len);
            if (obuf != null) out.write(obuf);
        }
        byte[] obuf = ci.doFinal();
        if (obuf != null) out.write(obuf);
    }

    private static void processFile(Cipher ci, String inFile, String outFile)
            throws IllegalBlockSizeException, BadPaddingException, IOException {
        try (FileInputStream in = new FileInputStream(inFile);
             FileOutputStream out = new FileOutputStream(outFile)) {
            processFile(ci, in, out);
        }
    }

    public static void encryptRSA(byte[] privateKey, String inputFilepath)
            throws NoSuchAlgorithmException, InvalidKeySpecException,
            NoSuchPaddingException, BadPaddingException, InvalidKeyException,
            IllegalBlockSizeException, IOException {

        PKCS8EncodedKeySpec ks = new PKCS8EncodedKeySpec(privateKey);
        KeyFactory kf = KeyFactory.getInstance("RSA");
        PrivateKey pvt = kf.generatePrivate(ks);

        Cipher cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
        cipher.init(Cipher.ENCRYPT_MODE, pvt);

        File inputFile = new File(inputFilepath);
        File tempOutputFile = File.createTempFile("encrypted", ".tmp", inputFile.getParentFile());

        processFile(cipher, inputFilepath, tempOutputFile.getAbsolutePath());

        Files.move(tempOutputFile.toPath(), inputFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
    }

    public static void decryptRSA(byte[] publicKey, String inputFilepath)
            throws NoSuchAlgorithmException, InvalidKeySpecException,
            NoSuchPaddingException, BadPaddingException, InvalidKeyException,
            IllegalBlockSizeException, IOException {

        X509EncodedKeySpec ks = new X509EncodedKeySpec(publicKey);
        KeyFactory kf = KeyFactory.getInstance("RSA");
        PublicKey pub = kf.generatePublic(ks);

        Cipher cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
        cipher.init(Cipher.DECRYPT_MODE, pub);

        File inputFile = new File(inputFilepath);
        File tempOutputFile = File.createTempFile("decrypted", ".tmp", inputFile.getParentFile());

        processFile(cipher, inputFilepath, tempOutputFile.getAbsolutePath());

        Files.move(tempOutputFile.toPath(), inputFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
    }

    public static void encryptRSAWithAES(byte[] privateKey, String inputFilepath)
            throws NoSuchAlgorithmException, InvalidAlgorithmParameterException,
            InvalidKeyException, InvalidKeySpecException, NoSuchPaddingException,
            BadPaddingException, IllegalBlockSizeException, IOException {

        PKCS8EncodedKeySpec ks = new PKCS8EncodedKeySpec(privateKey);
        KeyFactory kf = KeyFactory.getInstance("RSA");
        PrivateKey pvt = kf.generatePrivate(ks);

        KeyGenerator kgen = KeyGenerator.getInstance("AES");
        kgen.init(128);
        SecretKey skey = kgen.generateKey();

        byte[] iv = new byte[128 / 8];
        srandom.nextBytes(iv);
        IvParameterSpec ivspec = new IvParameterSpec(iv);

        File inputFile = new File(inputFilepath);
        File tempOutputFile = File.createTempFile("encrypted", ".tmp", inputFile.getParentFile());

        try (FileOutputStream out = new FileOutputStream(tempOutputFile)) {
            Cipher cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
            cipher.init(Cipher.ENCRYPT_MODE, pvt);
            byte[] b = cipher.doFinal(skey.getEncoded());
            out.write(b);

            out.write(iv);

            Cipher ci = Cipher.getInstance("AES/CBC/PKCS5Padding");
            ci.init(Cipher.ENCRYPT_MODE, skey, ivspec);
            try (FileInputStream in = new FileInputStream(inputFile)) {
                processFile(ci, in, out);
            }
        }

        Files.move(tempOutputFile.toPath(), inputFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
    }

    public static void decryptRSAWithAES(byte[] publicKey, String inputFilepath)
            throws NoSuchAlgorithmException, InvalidAlgorithmParameterException,
            InvalidKeyException, InvalidKeySpecException, NoSuchPaddingException,
            BadPaddingException, IllegalBlockSizeException, IOException {

        X509EncodedKeySpec ks = new X509EncodedKeySpec(publicKey);
        KeyFactory kf = KeyFactory.getInstance("RSA");
        PublicKey pub = kf.generatePublic(ks);

        File inputFile = new File(inputFilepath);
        File tempOutputFile = File.createTempFile("decrypted", ".tmp", inputFile.getParentFile());

        try (FileInputStream in = new FileInputStream(inputFile);
             FileOutputStream out = new FileOutputStream(tempOutputFile)) {
            SecretKeySpec skey = null;

            Cipher cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
            cipher.init(Cipher.DECRYPT_MODE, pub);
            byte[] b = new byte[256];
            in.read(b);
            byte[] keyb = cipher.doFinal(b);
            skey = new SecretKeySpec(keyb, "AES");

            byte[] iv = new byte[128 / 8];
            in.read(iv);
            IvParameterSpec ivspec = new IvParameterSpec(iv);

            Cipher ci = Cipher.getInstance("AES/CBC/PKCS5Padding");
            ci.init(Cipher.DECRYPT_MODE, skey, ivspec);

            processFile(ci, in, out);
        }

        Files.move(tempOutputFile.toPath(), inputFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
    }

    private static void doCryptoAES(int cipherMode, File inputFile, File outputFile, byte[] key) throws Exception {
        try (FileInputStream inputStream = new FileInputStream(inputFile);
             FileOutputStream outputStream = new FileOutputStream(outputFile)) {

            SecretKeySpec secretKey = new SecretKeySpec(key, "AES");
            Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
            cipher.init(cipherMode, secretKey);

            byte[] inputBytes = new byte[(int) inputFile.length()];
            inputStream.read(inputBytes);

            byte[] outputBytes = cipher.doFinal(inputBytes);

            outputStream.write(outputBytes);
        }
    }

    public static void encryptFileAES(byte[] key, String inputFilepath) throws Exception {
        File inputFile = new File(inputFilepath);
        File tempOutputFile = File.createTempFile("encrypted", ".tmp", inputFile.getParentFile());

        doCryptoAES(Cipher.ENCRYPT_MODE, inputFile, tempOutputFile, key);

        Files.move(tempOutputFile.toPath(), inputFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
    }

    public static void decryptFileAES(byte[] key, String inputFilepath) throws Exception {
        File inputFile = new File(inputFilepath);
        File tempOutputFile = File.createTempFile("decrypted", ".tmp", inputFile.getParentFile());

        doCryptoAES(Cipher.DECRYPT_MODE, inputFile, tempOutputFile, key);

        Files.move(tempOutputFile.toPath(), inputFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
    }

    public static void generateKeyAES(String password, String keyPath) throws Exception {
        MessageDigest sha = MessageDigest.getInstance("SHA-1");
        byte[] key = Arrays.copyOf(sha.digest(password.getBytes("UTF-8")), 16);
        try (FileOutputStream out = new FileOutputStream(keyPath + "AES.key")) {
            out.write(key);
        }
    }

    static public void generateKeyRSA(String keyPath)
            throws java.security.NoSuchAlgorithmException,
            java.io.IOException {

        KeyPairGenerator kpg = KeyPairGenerator.getInstance("RSA");
        kpg.initialize(2048);
        KeyPair kp = kpg.generateKeyPair();
        try (FileOutputStream out = new FileOutputStream(keyPath + "RSA.key")) {
            out.write(kp.getPrivate().getEncoded());
        }

        try (FileOutputStream out = new FileOutputStream(keyPath + "RSA.pub")) {
            out.write(kp.getPublic().getEncoded());
        }
    }

    public static void copyFile(Path sourcePath, Path destinationPath) throws IOException {
        Files.copy(sourcePath, destinationPath, StandardCopyOption.REPLACE_EXISTING);
    }


}
