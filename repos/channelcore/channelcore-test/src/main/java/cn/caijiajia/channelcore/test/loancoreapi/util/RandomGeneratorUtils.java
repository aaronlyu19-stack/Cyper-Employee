package cn.caijiajia.channelcore.test.loancoreapi.util;

import java.util.Random;

public class RandomGeneratorUtils {

    private static final Random random = new Random();

    // 生成随机的中国大陆手机号
    public static String generateRandomPhoneNumber() {
        // 手机号前缀
        String[] prefixes = {"13", "14", "15", "17", "18", "19"};
        String prefix = prefixes[random.nextInt(prefixes.length)];
        // 生成后9位数字
        StringBuilder sb = new StringBuilder(prefix);
        for (int i = 0; i < 9; i++) {
            sb.append(random.nextInt(10));
        }
        return sb.toString();
    }

    // 生成随机的中国大陆身份证号（18位）
    public static String generateRandomIdNumber() {
        // 地区码（6位）
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 6; i++) {
            sb.append(random.nextInt(10));
        }
        // 出生日期（8位，假设年龄在18到65岁之间）
        int year = 1958 + random.nextInt(47);
        int month = 1 + random.nextInt(12);
        int day = 1 + random.nextInt(28); // 简单起见，每个月都按28天算
        sb.append(String.format("%04d%02d%02d", year, month, day));
        // 顺序码（3位）
        for (int i = 0; i < 3; i++) {
            sb.append(random.nextInt(10));
        }
        // 校验码（1位）
        sb.append(calculateCheckCode(sb.toString()));
        return sb.toString();
    }

    // 计算身份证校验码
    private static char calculateCheckCode(String idNumber) {
        int[] weight = {7, 9, 10, 5, 8, 4, 2, 1, 6, 3, 7, 9, 10, 5, 8, 4, 2};
        char[] validate = {'1', '0', 'X', '9', '8', '7', '6', '5', '4', '3', '2'};
        int sum = 0;
        for (int i = 0; i < 17; i++) {
            sum += (idNumber.charAt(i) - '0') * weight[i];
        }
        return validate[sum % 11];
    }

    public static void main(String[] args) {
        System.out.println("随机手机号: " + generateRandomPhoneNumber());
        System.out.println("随机身份证号: " + generateRandomIdNumber());
    }
}