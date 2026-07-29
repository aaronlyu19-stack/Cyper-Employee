package cn.caijiajia.repayengine.common.api.constant;

/**
 * 小贷主体bizflow常量
 * @description: 小贷主体bizflow常量
 * @author: wuqingwu
 * @create: 2024/09/10 15:27
 */
public class BizFlowConst {


    public static final String REPAY_SUBMIT_BIZFLOW_KEY_V1_APPLY = "PF-focusloanTrade-repayapply_orderpay_v1"; //还款同步申请流程V1
    public static final String REPAY_SUBMIT_BIZFLOW_KEY_V1_HANDLE = "PF-focusloanTrade-repayhandle_orderpay_v1"; //还款异步处理流程V1


    //同步
    public static final String REPAY_APPLY_PROCESS_NODE_PN110001 = "PN110001";//准入校验
    public static final String REPAY_APPLY_PROCESS_NODE_PN110010 = "PN110010";//请求幂等
//    public static final String REPAY_APPLY_PROCESS_NODE_PN120080 = "PN120080";//支付工具初始化
    public static final String REPAY_APPLY_PROCESS_NODE_PN130090 = "PN130090";//保存请求信息
    public static final String REPAY_APPLY_PROCESS_NODE_PN130688 = "PN130688";//订单信息初始化
    public static final String REPAY_APPLY_PROCESS_NODE_PN140010 = "PN140010";//拆还款单
    public static final String REPAY_APPLY_PROCESS_NODE_PN140020 = "PN140020";//锁单
    public static final String REPAY_APPLY_PROCESS_NODE_PN140030 = "PN140030";//还款试算
    public static final String REPAY_APPLY_PROCESS_NODE_PN140050 = "PN140050";//保存还款单
    public static final String REPAY_APPLY_PROCESS_NODE_PN150010 = "PN150010";//启动异步流程

    //异步
    public static final String REPAY_APPLY_PROCESS_NODE_PN160030 = "PN160030";//拆扣款单
    public static final String REPAY_APPLY_PROCESS_NODE_PN160090 = "PN160090";//保存扣款单
    public static final String REPAY_APPLY_PROCESS_NODE_PN170010 = "PN170010";//分账金额计算
    public static final String REPAY_APPLY_PROCESS_NODE_PN170021 = "PN170021";//执行扣款
    public static final String REPAY_APPLY_PROCESS_NODE_PN170025 = "PN170025";//查询扣款结果
    public static final String REPAY_APPLY_PROCESS_NODE_PN170029 = "PN170029";//TC记账
    public static final String REPAY_APPLY_PROCESS_NODE_PN170030 = "PN170030";//生成入账单
    public static final String REPAY_APPLY_PROCESS_NODE_PN170036 = "PN170036";//客账入账
    public static final String REPAY_APPLY_PROCESS_NODE_PN170040 = "PN170040";//入账后更新还款状态
    public static final String REPAY_APPLY_PROCESS_NODE_PN170050 = "PN170050";//获取客账入账明细
    public static final String REPAY_APPLY_PROCESS_NODE_PN170055 = "PN170055";//入账后更新订单信息
    public static final String REPAY_APPLY_PROCESS_NODE_PN170060 = "PN170060";//恢复额度
    public static final String REPAY_APPLY_PROCESS_NODE_PN170090 = "PN170090";//订单解锁
    public static final String REPAY_APPLY_PROCESS_NODE_PN180050 = "PN180050";//发送结果消息
    public static final String REPAY_APPLY_PROCESS_NODE_PN999999 = "PN999999";//收尾节点




    //==========================================无担保场景，同步数禾侧扣款信息流程 start=========================================/
    /**
     * 【小贷无担保迁移改造】无担保场景下的bizflow流程key
     * 无担保场景：数禾侧已完成扣款，需要将扣款信息同步到还款引擎进行落库和记账
     */
    public static final String REPAY_BIZFLOW_SYN_DEDUCT_V1_APPLY = "PF-focusloanTrade-syn_deduct_submit_v1"; //同步申请V1
    public static final String REPAY_BIZFLOW_SYN_DEDUCT_V1_HANDLE = "PF-focusloanTrade-syn_deduct_handle_v1"; //异步流程V1

    //同步
    // 以下节点与有担保流程复用，无需重复定义
//    public static final String REPAY_APPLY_PROCESS_NODE_PN110001 = "PN110001";//准入校验
//    public static final String REPAY_APPLY_PROCESS_NODE_PN110010 = "PN110010";//请求幂等
//    public static final String REPAY_APPLY_PROCESS_NODE_PN130688 = "PN130688";//订单信息初始化
//    public static final String REPAY_APPLY_PROCESS_NODE_PN130090 = "PN130090";//保存请求信息
//    public static final String REPAY_APPLY_PROCESS_NODE_PN140010 = "PN140010";//拆还款单
//    public static final String REPAY_APPLY_PROCESS_NODE_PN140050 = "PN140050";//保存还款单
    /**
     * 【小贷无担保迁移改造】启动异步流程节点
     * 与有担保场景的PN150010节点不同，无担保场景需要根据已有的扣款单信息启动异步流程
     */
    public static final String REPAY_APPLY_PROCESS_NODE_PN150110 = "PN150110";//启动异步流程

    //异步
    /**
     * 【小贷无担保迁移改造】拆扣款单节点
     * 根据请求中携带的扣款单信息(DeductBillReq)生成系统内部扣款单(DeductBill)
     */
    public static final String REPAY_APPLY_PROCESS_NODE_PN160130 = "PN160130";//拆扣款单
//    public static final String REPAY_APPLY_PROCESS_NODE_PN160090 = "PN160090";//保存扣款单
//    public static final String REPAY_APPLY_PROCESS_NODE_PN170029 = "PN170029";//TC记账
    /**
     * 【小贷无担保迁移改造】模拟客账入账节点
     * 无担保场景下，数禾侧已完成扣款，此节点只需更新扣款单的记账状态为成功
     */
    public static final String REPAY_APPLY_PROCESS_NODE_PN170136 = "PN170136";//模拟客账入账
//    public static final String REPAY_APPLY_PROCESS_NODE_PN170040 = "PN170040";//入账后更新还款状态
//    public static final String REPAY_APPLY_PROCESS_NODE_PN999999 = "PN999999";//收尾节点


    //==========================================无担保场景，同步数禾侧扣款信息流程 end=========================================/

















}
