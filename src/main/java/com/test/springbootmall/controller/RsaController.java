package com.test.springbootmall.controller;

import org.springframework.web.bind.annotation.*;

import javax.crypto.Cipher;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.*;
import java.util.Base64;


@RestController
@RequestMapping("/rsa")
public class RsaController {
    // RSA 金鑰存放位置
    private static final String RSA_DIR = "D:\\rsaTest";
    @PostMapping("/generate")
    public String generateRsaKey() throws Exception {

        // 建立資料夾
        Path directory = Paths.get(RSA_DIR);
        Files.createDirectories(directory);

        // 產生 RSA 金鑰
        KeyPairGenerator keyPairGenerator =
                KeyPairGenerator.getInstance("RSA");

        // 2048 bit
        keyPairGenerator.initialize(2048);

        KeyPair keyPair = keyPairGenerator.generateKeyPair();

        // 取得公鑰、私鑰
        PublicKey publicKey = keyPair.getPublic();
        PrivateKey privateKey = keyPair.getPrivate();

        // Base64
        String publicKeyBase64 =
                Base64.getEncoder().encodeToString(publicKey.getEncoded());

        String privateKeyBase64 =
                Base64.getEncoder().encodeToString(privateKey.getEncoded());

        // 寫入檔案
        Path publicKeyPath =
                Paths.get(RSA_DIR, "public.key");

        Path privateKeyPath =
                Paths.get(RSA_DIR, "private.key");

        Files.write(
                publicKeyPath,
                publicKeyBase64.getBytes(StandardCharsets.UTF_8)
        );

        Files.write(
                privateKeyPath,
                privateKeyBase64.getBytes(StandardCharsets.UTF_8)
        );

        return "RSA 金鑰產生成功！\n"
                + "公鑰：" + publicKeyPath + "\n"
                + "私鑰：" + privateKeyPath;
    }

    /**
     * 傳入字串
     * 公鑰加密
     * 私鑰解密
     */
    @PostMapping("/encrypt-decrypt")
    public String encryptDecrypt(@RequestBody String text)
            throws Exception {

        // 讀取公私鑰
        PublicKey publicKey = loadPublicKey();
        PrivateKey privateKey = loadPrivateKey();

        // =========================
        // 1. 公鑰加密
        // =========================

        Cipher encryptCipher = Cipher.getInstance("RSA");
        encryptCipher.init(
                Cipher.ENCRYPT_MODE,
                publicKey
        );

        byte[] encryptedBytes =
                encryptCipher.doFinal(
                        text.getBytes(StandardCharsets.UTF_8)
                );

        // RSA 加密後通常會轉 Base64，方便傳輸
        String encryptedText =
                Base64.getEncoder()
                        .encodeToString(encryptedBytes);


        // =========================
        // 2. 私鑰解密
        // =========================

        Cipher decryptCipher = Cipher.getInstance("RSA");
        decryptCipher.init(
                Cipher.DECRYPT_MODE,
                privateKey
        );

        byte[] decryptedBytes =
                decryptCipher.doFinal(
                        Base64.getDecoder()
                                .decode(encryptedText)
                );

        String decryptedText =
                new String(
                        decryptedBytes,
                        StandardCharsets.UTF_8
                );


        return "原始文字：" + text + "\n"
                + "加密後：" + encryptedText + "\n"
                + "解密後：" + decryptedText;
    }


    /**
     * 讀取公鑰
     */
    private PublicKey loadPublicKey() throws Exception {


        String key = new String(
                Files.readAllBytes(
                        Paths.get(RSA_DIR, "public.key")
                ),
                StandardCharsets.UTF_8
        );

        byte[] keyBytes =
                Base64.getDecoder().decode(key);

        KeyFactory keyFactory =
                KeyFactory.getInstance("RSA");

        return keyFactory.generatePublic(
                new java.security.spec.X509EncodedKeySpec(keyBytes)
        );
    }


    /**
     * 讀取私鑰
     */
    private PrivateKey loadPrivateKey() throws Exception {


        String key = new String(
                Files.readAllBytes(
                        Paths.get(RSA_DIR, "private.key")
                ),
                StandardCharsets.UTF_8
        );

        byte[] keyBytes =
                Base64.getDecoder().decode(key);

        KeyFactory keyFactory =
                KeyFactory.getInstance("RSA");

        return keyFactory.generatePrivate(
                new java.security.spec.PKCS8EncodedKeySpec(keyBytes)
        );
    }


}
