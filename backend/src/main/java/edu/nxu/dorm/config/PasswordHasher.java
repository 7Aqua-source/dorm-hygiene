package edu.nxu.dorm.config;

import org.springframework.stereotype.Component;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.HexFormat;

/**
 * 密码加盐哈希：用 JDK 自带 PBKDF2WithHmacSHA256（不打第三方包，也不引入 Spring Security）。
 * 存储格式固定四段：pbkdf2$迭代次数$盐(hex)$摘要(hex)，整串长度 94，符合表 7 的 VARCHAR(100)。
 * 校验时从库里的串解析出盐和迭代次数重新算，再用常量时间比较，避免明文入库与简单的时序侧信道。
 */
@Component
public class PasswordHasher {

    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final int ITERATIONS = 10000;
    private static final int SALT_BYTES = 8;
    private static final int KEY_BITS = 256;
    private static final String PREFIX = "pbkdf2";

    private final SecureRandom random = new SecureRandom();

    /** 生成新密码的哈希串（种子数据里的串就是用同样的算法离线算出来的） */
    public String encode(String rawPassword) {
        byte[] salt = new byte[SALT_BYTES];
        random.nextBytes(salt);
        return PREFIX + "$" + ITERATIONS + "$" + HexFormat.of().formatHex(salt) + "$" + hash(rawPassword, salt, ITERATIONS);
    }

    /** 校验明文与库内哈希是否匹配；格式不对一律判失败，不抛异常 */
    public boolean matches(String rawPassword, String stored) {
        if (rawPassword == null || stored == null) {
            return false;
        }
        String[] parts = stored.split("\\$");
        if (parts.length != 4 || !PREFIX.equals(parts[0])) {
            return false;
        }
        try {
            int iterations = Integer.parseInt(parts[1]);
            byte[] salt = HexFormat.of().parseHex(parts[2]);
            String expected = parts[3];
            String actual = hash(rawPassword, salt, iterations);
            return MessageDigest.isEqual(expected.getBytes(), actual.getBytes());
        } catch (RuntimeException e) {
            return false;
        }
    }

    private String hash(String rawPassword, byte[] salt, int iterations) {
        try {
            PBEKeySpec spec = new PBEKeySpec(rawPassword.toCharArray(), salt, iterations, KEY_BITS);
            SecretKeyFactory factory = SecretKeyFactory.getInstance(ALGORITHM);
            byte[] key = factory.generateSecret(spec).getEncoded();
            spec.clearPassword();
            return HexFormat.of().formatHex(key);
        } catch (Exception e) {
            throw new IllegalStateException("密码哈希计算失败", e);
        }
    }
}
