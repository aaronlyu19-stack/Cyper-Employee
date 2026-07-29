package cn.caijiajia.channelcoreapi.constants.file;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.lang.NonNull;

import java.util.Arrays;
import java.util.List;

/**
 * <pre>
 * 文件批处理类型
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/4/22
 */
@Getter
@AllArgsConstructor
public enum TradeBatchFileType {

    /**
     * 借款对账文件
     */
    LEND_FILE("借款对账文件"),
    /**
     * 还款对账文件
     */
    REPAY_FILE("还款对账文件"),
    /**
     * 授信对账文件
     */
    CREDIT_FILE("授信对账文件"),
    /**
     * 还款计划对账文件
     */
    REPAY_PLAN_FILE("还款计划对账文件"),
    /**
     *代偿结果明细文件
     */
    COMPENSATE_FILE("代偿结果明细文件"),
    /**
     * 协议对账文件（借款后对账）
     */
    CONTRACT_FILE("协议对账文件"),
    /**
     * 协议对账文件（授信后对账）
     */
    CREDIT_CONTRACT_FILE("授信后协议对账文件"),
    /**
     * 账户对账文件
     */
    ACCOUNT_FILE("账户对账文件"),
    /**
     * 凭证文件
     */
    CERT_FILE("凭证文件"),

    ;

    private final String fileName;

    /**
     * 是对账信贷文件
     *
     * @param tradeBatchFileType 文件类型
     * @return true-是账务文件，false-不是账务文件
     */
    public static boolean isReconLoanFile(@NonNull TradeBatchFileType tradeBatchFileType) {
        return LEND_FILE.equals(tradeBatchFileType)
                || REPAY_FILE.equals(tradeBatchFileType)
                || CREDIT_FILE.equals(tradeBatchFileType)
                || REPAY_PLAN_FILE.equals(tradeBatchFileType)
                || COMPENSATE_FILE.equals(tradeBatchFileType);
    }

    /**
     * 获取协议对账文件类型
     *
     * @return 协议对账文件类型
     */
    public static List<TradeBatchFileType> contractTypeList() {
        return Arrays.asList(CONTRACT_FILE, CREDIT_CONTRACT_FILE);
    }

    /**
     * 根据枚举名称获取文件类型
     *
     * @param name 枚举名称
     * @return 文件类型
     */
    public static TradeBatchFileType getByName(String name) {
        for (TradeBatchFileType tradeBatchFileType : TradeBatchFileType.values()) {
            if (tradeBatchFileType.name().equals(name)) {
                return tradeBatchFileType;
            }
        }
        return null;
    }
}
