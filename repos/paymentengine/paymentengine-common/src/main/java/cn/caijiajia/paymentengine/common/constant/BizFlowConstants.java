package cn.caijiajia.paymentengine.common.constant;

/**
 * @description: BizFlow beanName
 * @author: wuqingwu
 * @create: 2021/11/01 15:26
 */
public class BizFlowConstants {

    /**
     * 一键绑卡同步流程
     */
    public static final String PAYMENTENGINE_ONE_CLICK_BIND_CARD_APPLY_FLOW = "PaymentEngine_One_Click_Bind_Card_Apply_Flow_V1.0.0";
    public static final String ONE_APPLY_V1_0_0 = "one_apply_v1_0_0";
    /**
     * 一键绑卡异步流程
     */
    public static final String PAYMENTENGINE_ONE_CLICK_BIND_CARD_HANDLE_FLOW = "PaymentEngine_One_Click_Bind_Card_Handle_Flow_V1.0.0";
    public static final String ONE_HANDLE_V1_0_0 = "one_handle_v1_0_0";
    /**
     * 银行卡绑定申请流程
     */
    public static final String PAYMENTENGINE_COMMON_BIND_CARD_APPLY_FLOW = "PaymentEngine_Common_Bind_Card_Apply_Flow_V1.0.0";
    public static final String TRY_BIND_FLOW = "try_bind_flow";

    /**
     * 银行卡绑定确认流程
     */
    public static final String PAYMENTENGINE_COMMON_BIND_CARD_HANDLE_FLOW = "PaymentEngine_Common_Bind_Card_Handle_Flow_V1.0.0";
    public static final String CONFIRM_BIND_FLOW = "confirm_bind_flow";
    /**
     * 银行卡绑定确认子流程
     */
    public static final String PAYMENTENGINE_BIND_CARD_HANDLE_SUB_FLOW = "PaymentEngine_Bind_Card_Handle_Sub_Flow_V1.0.0";
    public static final String CONFIRM_SUB_BIND_FLOW = "confirm_sub_bind_flow";

    /**
     * 设置默认卡流程
     */
    public static final String PAYMENTENGINE_BIND_DEFAULT_CARD_HANDLE_FLOW = "PaymentEngine_Bind_Default_Card_Apply_Flow_V1.0.0";
    public static final String DEFAULT_CARD_FLOW = "default_card_flow";

    /**
     * 静默绑卡流程
     */
    public static final String PAYMENTENGINE_NO_CODE_BIND_CARD_FLOW = "PF-tradebiz-paymentengine_no_code_bind_card_flow";

    /**
     * 解绑卡流程
     */
    public static final String UN_BIND_CARD_FLOW = "PF-tradebiz-unbind_card_flow_v1";

    /**
     * 解绑卡校验流程（仅校验，不涉及数据库操作）
     * 与 UN_BIND_CARD_FLOW 的区别：
     * 1. 不检查数据库中是否存在重复申请
     * 2. 不记录失败信息到数据库
     * 3. 仅执行业务规则校验，用于前置校验场景
     */
    public static final String UN_BIND_CARD_CHECK_FLOW = "PF-tradebiz-unbind_card_check_flow_v1";

    /**
     * 更新签约卡流程
     */
    public static final String PAYMENTENGINE_REFRESH_SIGN_CARD_FLOW = "PF-tradebiz-paymentengine_refresh_sign_card_flow";



    public static final String COMMON_PROCESS_NODE_P000000 = "P000000";
    public static final String COMMON_PROCESS_NODE_P999999 = "P999999";

    /*****************    一键绑卡  process name  start        *************************/
    public static final String ONE_CLICK_BIND_CARD_APPLY_NODE_P010001 = "P010001";//验参、受理
    public static final String ONE_CLICK_BIND_CARD_APPLY_NODE_P010002 = "P010002";//幂等
    public static final String ONE_CLICK_BIND_CARD_APPLY_NODE_P010010 = "P010010";//落库
    public static final String ONE_CLICK_BIND_CARD_APPLY_NODE_P020010 = "P020010";//银行
    public static final String ONE_CLICK_BIND_CARD_APPLY_NODE_P020020 = "P020020";//更新库
    public static final String ONE_CLICK_BIND_CARD_APPLY_NODE_P030010 = "P030010";//异步
    public static final String ONE_CLICK_BIND_CARD_APPLY_NODE_P050010 = "P050010";//返回参数


    public static final String ONE_CLICK_BIND_CARD_HANDLE_NODE_P070001 = "P070001";//异步初始化
    public static final String ONE_CLICK_BIND_CARD_HANDLE_NODE_P070005 = "P070005";//H5结果处理
    public static final String ONE_CLICK_BIND_CARD_HANDLE_NODE_P070010 = "P070010";//查询结果
    public static final String ONE_CLICK_BIND_CARD_HANDLE_NODE_P070020 = "P070020";//绑卡
    public static final String ONE_CLICK_BIND_CARD_HANDLE_NODE_P070020V1 = "P070020V1";//客户中心绑卡
    public static final String ONE_CLICK_BIND_CARD_HANDLE_NODE_P070030 = "P070030";//获取卡bin信息
    public static final String ONE_CLICK_BIND_CARD_HANDLE_NODE_P080010 = "P080010";//消息
    /*****************    一键绑卡  process name  end        *************************/


    /*****************    策略决策  process name  start        *************************/
    public static final String COMMON_BIND_CARD_STRATEGY_NODE_P900010 = "P900010";//策略输入项处理
    public static final String COMMON_BIND_CARD_STRATEGY_NODE_P900020 = "P900020";//策略输出项处理
    /*****************    策略决策  process name  end        *************************/


    /*****************    try绑卡  process name  start        *************************/
    public static final String COMMON_BIND_CARD_APPLY_NODE_P110001 = "P110001";//验参、受理
    public static final String COMMON_BIND_CARD_APPLY_NODE_P110002 = "P110002";//幂等
    public static final String COMMON_BIND_CARD_APPLY_NODE_P110010 = "P110010";//获取用户名称/校验一致性，卡id和卡号一致性
    public static final String COMMON_BIND_CARD_APPLY_NODE_P120010 = "P120010";//获取卡bin、验证卡类型
    public static final String COMMON_BIND_CARD_APPLY_NODE_P120020 = "P120020";//落库 INIT
    public static final String COMMON_BIND_CARD_APPLY_NODE_P120030 = "P120030";//协议绑卡获取协议配置
    public static final String COMMON_BIND_CARD_APPLY_NODE_P130010 = "P130010";//各渠道绑卡
    public static final String COMMON_BIND_CARD_APPLY_NODE_P130015 = "P130015";//兜底决策节点
    public static final String COMMON_BIND_CARD_APPLY_NODE_P130020 = "P130020";//更新记录,验证信息落库
    public static final String COMMON_BIND_CARD_APPLY_NODE_P190010 = "P190010";//组织返回参数
    /*****************    try绑卡  process name  end        *************************/


    /*****************    confirm绑卡  process name  start  *************************/
    public static final String COMMON_BIND_CARD_HANDLE_NODE_P210001 = "P210001";//验参、受理
    public static final String COMMON_BIND_CARD_HANDLE_NODE_P210010 = "P210010";//流水校验
    public static final String COMMON_BIND_CARD_HANDLE_NODE_P220010 = "P220010";//渠道确认绑卡

    public static final String COMMON_BIND_CARD_HANDLE_NODE_P210050 = "P210050";//异同步决策
    public static final String COMMON_BIND_CARD_HANDLE_NODE_P210052 = "P210052";//异步执行子流程

    //以下更新为子流程 2022年05月20日18:52:27
    public static final String COMMON_BIND_CARD_HANDLE_NODE_P220011 = "P220011";//查询渠道绑卡结果
    public static final String COMMON_BIND_CARD_HANDLE_NODE_P220020 = "P220020";//强制更新卡手机号(cardId不为空时)
    public static final String COMMON_BIND_CARD_HANDLE_NODE_P220020V1 = "P220020V1";//强制更新卡手机号(cardId不为空时)
    public static final String COMMON_BIND_CARD_HANDLE_NODE_P220030 = "P220030";//card系统绑卡(实名、非实名接口不同)
    public static final String COMMON_BIND_CARD_HANDLE_NODE_P220030V1 = "P220030V1";//客户中心系统绑卡
    public static final String COMMON_BIND_CARD_HANDLE_NODE_P230010 = "P230010";//设置资方默认卡
    public static final String COMMON_BIND_CARD_HANDLE_NODE_P230020 = "P230020";//设置数禾默认卡(过度需求，后续此节点直接下掉)
    public static final String COMMON_BIND_CARD_HANDLE_NODE_P230060 = "P230060";//记录卡特征
    public static final String COMMON_BIND_CARD_HANDLE_NODE_P230070 = "P230070";//设置卡绑定关系
    public static final String COMMON_BIND_CARD_HANDLE_NODE_P240010 = "P240010";//发送消息
    public static final String COMMON_BIND_CARD_HANDLE_NODE_P250010 = "P250010";//组织返回参数

    /*****************    confirm绑卡  process name  end        *************************/


    /*****************    设置默认卡  process name  start        *************************/
    public static final String BIND_DEFAULT_CARD_APPLY_NODE_P300001 = "P300001";//验参、受理
    public static final String BIND_DEFAULT_CARD_APPLY_NODE_P300010 = "P300010";//卡信息校验
    public static final String BIND_DEFAULT_CARD_APPLY_NODE_P310010 = "P310010";//资方默认卡绑定
    public static final String BIND_DEFAULT_CARD_APPLY_NODE_P310020 = "P310020";//数禾默认卡绑定
    public static final String BIND_DEFAULT_CARD_APPLY_NODE_P320010 = "P320010";//记录卡特征
    public static final String BIND_DEFAULT_CARD_APPLY_NODE_P320020 = "P320020";//客户中心设置默认卡
    public static final String BIND_DEFAULT_CARD_APPLY_NODE_P330010 = "P330010";//发送消息
    /*****************    设置默认卡  process name  end        *************************/


    /*****************    静默绑卡  process name  start        *************************/
    public static final String NO_CODE_BIND_CARD_NODE_P500001 = "P500001";//验参、受理
    public static final String NO_CODE_BIND_CARD_NODE_P500010 = "P500010";//四要素校验
    public static final String NO_CODE_BIND_CARD_NODE_P500020 = "P500020";//客户中心绑卡
    public static final String NO_CODE_BIND_CARD_NODE_P500030 = "P500030";//同步协议号信息
    public static final String NO_CODE_BIND_CARD_NODE_P500040 = "P500040";//绑卡生产协议
    /*****************    静默绑卡  process name  end        *************************/



    /*****************    解绑卡  process name  start        *************************/
    public static final String UN_BIND_CARD_NODE_P600001 = "P600001";//验参、受理
    public static final String UN_BIND_CARD_NODE_P600010 = "P600010";//保存记录
    public static final String UN_BIND_CARD_NODE_P600100 = "P600100";//卡信息获取
    // 解绑卡校验流程专用节点：卡信息获取（不涉及数据库操作，仅用于业务规则校验）
    public static final String UN_BIND_CARD_CHECK_NODE_P600100 = "checkP600100";//卡信息获取
    public static final String UN_BIND_CARD_NODE_P600200 = "P600200";//在贷订单获取并过滤
    public static final String UN_BIND_CARD_NODE_P600300 = "P600300";//已下线轻资产和分润资方在贷订单过滤
    public static final String UN_BIND_CARD_NODE_P600400 = "P600400";//条件判断前置节点，处理条件参数
    public static final String UN_BIND_CARD_NODE_P600500 = "P600500";//18家唯一卡校验
    public static final String UN_BIND_CARD_NODE_P600600 = "P600600";//默认卡校验
    public static final String UN_BIND_CARD_NODE_P600900 = "P600900";//客户中心解绑卡
    public static final String UN_BIND_CARD_NODE_P600950 = "P600950";//更新记录
    /*****************    解绑卡  process name  end        *************************/



    /*****************    更新签约卡 process name  start        *************************/
    //客户中心绑卡 不可重试
    public static final String REFRESH_SIGN_CARD_NODE_P700010 = "P700010";
    //更新数据库 不可重试
    public static final String REFRESH_SIGN_CARD_NODE_P700020 = "P700020";
    //payment更新uid 可重试
    public static final String REFRESH_SIGN_CARD_NODE_P700030 = "P700030";
    //生成绑卡协议 可重试
    public static final String REFRESH_SIGN_CARD_NODE_P700040 = "P700040";
    /*****************    更新签约卡  process name  end        *************************/
}
