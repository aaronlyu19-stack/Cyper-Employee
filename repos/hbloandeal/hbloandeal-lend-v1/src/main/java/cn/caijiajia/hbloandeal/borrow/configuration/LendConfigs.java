package cn.caijiajia.hbloandeal.borrow.configuration;

import cn.caijiajia.confplus.starter.annotation.AppConf;
import cn.caijiajia.confplus.starter.annotation.ConfElement;
import cn.caijiajia.fundconfig.common.virtual.tables.FundsPartner;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.LendRule;
import cn.caijiajia.hbapplycollector.common.vo.loan.supplement.LoanSupplementItem;
import cn.caijiajia.hbloandeal.borrow.bo.*;
import cn.caijiajia.hbloandeal.common.bo.RiskForceBlockInfo;
import cn.caijiajia.hbloandeal.lend.resp.TryLendResp;
import cn.caijiajia.hbloandeal.lend.v2.common.ConfirmInfo;
import cn.caijiajia.hbloandeal.lend.v2.common.ExitInterceptInfo;
import cn.caijiajia.hbloandeal.lend.v2.common.LendTipInfo;
import cn.caijiajia.loanutil.bo.BankConfigBo;
import cn.caijiajia.riskbizcore.common.constant.BlockSupplementInfoType;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.Getter;

import java.util.List;
import java.util.Map;

/**
 * @author: create by wangtingting
 * @version: v1.0
 * @description: cn.caijiajia.hbloandeal.lend.configuration
 * @date:2020/7/10
 **/
@AppConf
@Getter
public class LendConfigs {



    /** 银行logo的URL	*/
    @ConfElement(name = "loan_bank_configs")
    private BankConfigBo bankConfig;

    /** 缓存过期时间*/
    @ConfElement(name = "hbloandeal_redis_timeout")
    private Integer redisTimeout = 1;

    /**
     * 各功能支持的最低客户端版本配置
     */
    @ConfElement(name = "hbloandeal_app_version_supported")
    private AppVersionConfig appVersionConfig;

    @ConfElement(name = "loan_account_block_contract_new")
    private Map<String, JSONObject> accountBtBlock;

    @ConfElement(name = "hbloandeal_loan_select_config")
    private Integer loanSelectConfig = 0;

    @ConfElement(name = "hbloandeal_firstLend_Optimize")
    private Integer firstLendOptimize=1;


    @ConfElement(name = "hbloandeal_default_blocked_message")
    private Map<String,String> defaultBlockedMessage;


    /**
     * 客户单埋点业务类型配置
     */
    @ConfElement(name = "hbloandeal_trackName_bizType")
    private Map<String,String> trackNameBizType;

    @ConfElement(name = "lendengine_asset_bank_limit")
    private AssetBankLimitConfig assetBankLimitConfig;

    @ConfElement(name = "hbloandeal_exceptionMapping_msg")
    private Map<String,String> exceptionMapping;

    @ConfElement(name = "hbloandeal_pre_loan_config")
    private HeavyPreLoanConfig heavyPreLoanConfig;


    /**
     * 资金方信息
     */
    @ConfElement(name = "FundsPartner")
    private Map<String, FundsPartner> fundsPartnerMap;// 数据Map<FundsPartner.bankCode-FundsPartner.assetId, FundsPartner>>

    /**
     * 资金方信息
     */
    @ConfElement(name = "LendRule")
    private Map<String, LendRule> fundsPartnerConfig;

    /**
     * 资方最小金额
     */
    @ConfElement(name = "lendengine_min_lend_amount_config")
    private LendEngineMinLendAmountConfig lendEngineMinLendAmountConfig;

    /**
     * 一键贷二期配置
     */
    @ConfElement(name = "hbloandeal_light_pre_loan_config")
    private LightPreLoanConfig lightPreLoanConfig;



    /** 新借款流程支持还呗代偿开关 */
    @ConfElement(name = "hbloandeal_preferred_lend_switch")
    private Integer preferredLendSwitch = 0;

    @ConfElement(name = "hbloandeal_lend_maintainence_config")
    private LendMaintainenceConfig lendMaintainenceConfig;


    /** 大额贷未路由出资方的最大可借金额*/
    @ConfElement(name="hbloandeal_noRoute_max_Lend_Amount_hugeLoan")
    private Integer noRouteMaxLendAmountForHugeLoan;


    /**
     * 贷中补件-总开关
     */
    @ConfElement(name = "hbloandeal_supplement_in_loaning_switch")
    private Integer supplementInLoaningSwitch = 0;

    /**
     * 贷中补件-灰度配置
     */
    @ConfElement(name = "hbloandeal_supplement_in_loaning_config")
    private Map<LoanSupplementItem, SupplementInLoaningConfig> supplementInLoaningConfig = Maps.newHashMap();

    /**
     * 贷中补件列表项跟中台风险阻断类型映射
     */
    @ConfElement(name = "hbloandeal_loan_supplement_item_type_mapping")
    private Map<LoanSupplementItem, List<BlockSupplementInfoType>> loanSupplementItemTypeMap = Maps.newHashMap();

    /**
     * 贷中补件-列表页信息
     */
    @ConfElement(name = "hbloandeal_list_supplement_info_config")
    private SupplementListPageConfig supplementListPageConfig;

    /**
     * 贷中补件-单个补件项退出拦截框信息
     */
    @ConfElement(name = "hbloandeal_exit_intercept_info_map")
    private Map<LoanSupplementItem, ExitInterceptInfo> exitInterceptInfoMap = Maps.newHashMap();

    /**
     * 贷中补件-单个页面补件信息
     */
    @ConfElement(name = "hbloandeal_single_supplement_info")
    private Map<BlockSupplementInfoType, SupplementInLoanConfirmInfo> singleSupplementInfoMap = Maps.newHashMap();

    /**
     * 贷中补件-列表页每项补件信息
     */
    @ConfElement(name = "hbloandeal_list_supplement_item_map")
    private Map<LoanSupplementItem, SupplementItemInfo> listSupplementItemMap = Maps.newHashMap();

    //借款2.0-金额提示栏配置,支持富文本
    @ConfElement(name = "hbloandeal_lend_tip_config")
    private Map<String, Map<String, LendTipInfo>> lendTipConfig;

    /** 借款优化配置开关 */
    @ConfElement(name = "hbloandeal_lend_fixed_bottom_switch_config")
    private Integer lendFixedBottomSwitch = 0;

    /** 借款优化配置 */
    @ConfElement(name = "hbloandeal_lend_optimize_config")
    private Map<String, String> lendOptimizeConfig;

    /** 特殊期数*/
    @ConfElement(name = "hbloandeal_special_stages")
    private List<Integer> specialStages = Lists.newArrayList(9, 18, 24);



    /**
     * 借款-个人信息精简灰度
     */
    @ConfElement(name = "hbloandeal_lend_personalInfo_gray_config")
    Integer lendPersonalInfoGrayConfig = 0;

}
