package cn.caijiajia.payment.common.constant;

/**
 * bizflow流程
 *
 * @author: wuqingwu
 * @create: 2025/05/19 20:10
 */
public class BizFlowMgrConstants {


    /**
     * 开户标识
     */
    public static final String SECOND_OPEN_ACCOUNT = "secondOpenAccount";


    /**
     * 资料保存
     */
    public static final String OPEN_ACCOUNT_PROCESS_PA000010 = "PA000010";
    /**
     * 文件上传sftp
     */
    public static final String OPEN_ACCOUNT_PROCESS_PA000020 = "PA000020";
    /**
     * 文件上传到渠道
     */
    public static final String OPEN_ACCOUNT_PROCESS_PA000030 = "PA000030";
    /**
     * 调用渠道首次开户申请
     */
    public static final String OPEN_ACCOUNT_PROCESS_PA000050 = "PA000050";
    /**
     * 查询开户结果
     */
    public static final String OPEN_ACCOUNT_PROCESS_PA000060 = "PA000060";
    /**
     * 二次开户调用渠道
     */
    public static final String OPEN_ACCOUNT_PROCESS_PA000150 = "PA000150";
    /**
     * 二次开户后同步资料
     */
    public static final String OPEN_ACCOUNT_PROCESS_PA000170 = "PA000170";


    /**
     * 修改银行信息
     */
    public static final String UPDATE_ACCOUNT_PROCESS_PA100010 = "PA100010";
    /**
     * 查询修改银行状态
     */
    public static final String UPDATE_ACCOUNT_PROCESS_PA100030 = "PA100030";
    /**
     * 修改账户信息
     */
    public static final String UPDATE_ACCOUNT_PROCESS_PA100050 = "PA100050";


}
