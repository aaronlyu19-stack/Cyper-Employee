package cn.caijiajia.customercenter.operation.configuration;

import cn.caijiajia.confplus.starter.annotation.AppConf;
import cn.caijiajia.confplus.starter.annotation.ConfElement;
import cn.caijiajia.customercenter.operation.bo.BpmConfigBo;
import cn.caijiajia.customercenter.operation.bo.QueryTreeBo;
import cn.caijiajia.customercenter.operation.bo.SysConfBo;
import lombok.Getter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 运营系统配置
 */
@AppConf
@Getter
public class CustomerCenterOperationConfigs {
    /**
     * 租户配置
     * {
     * "shuhe":{
     * "bpmUrl":"审批系统的域名"
     * }
     * }
     */
    @ConfElement(name = "customercenter_operation_system_host_configs")
    private Map<String, SysConfBo> systemHostConfigs = new HashMap<String, SysConfBo>() {
        {
            put("shuhe", SysConfBo.builder().host("xxx").bpmUrl("https://shuhe.caijj" +
                    ".net/awsbpm/r/w?cmd=com.awspaas.user.apps.shuhegroup.proplus_openFormUrl&orderNo=%s").build());
        }
    };

    /**
     * 审批直接通过配置
     * 为1不需要审批
     */
    @ConfElement(name = "customercenter_operation_approval_pass_config")
    private Integer approvalPassConfig = 0;



    /**
     * 系统功能开关控制集
     */
    @ConfElement(name = "customercenter_toggle_mapping")
    private Map<String, Integer> toggleMapping;

    /**
     * 账户注销 - 针对资方或产品进行过滤，不再校验订单是否结清
     */
    @ConfElement(name = "customercenter_close_account_asset_filter_map")
    private Map<String, List<String>> assetFilterMap;

    /**
     * 名单平台注销配置码
     */
    @ConfElement(name = "customercenter_close_account_config_code_mapping")
    private Map<String, String> closeAccountCodeMap;
    /**
     * 平台平台注销标签映射配置
     */
    @ConfElement(name = "customercenter_close_account_label_mapping")
    private Map<String, Map<String, String>> closeAccountLabelMap;

    /**
     * 出让订单状态列表
     */
    @ConfElement(name = "customercenter_close_account_transfer_status_list")
    private List<String> transferStatusList;

    /**
     * bpm 审批信息配置
     * CUSTOMERCENTER_OPERATION_TEMPLATE
     */
    @ConfElement(name = "customercenter_operation_bpm_configs")
    private BpmConfigBo operationBpmConfig;


  /*
   变更日志查询树配置
   {
        "title": "全部数据",
            "key": "all",
            "children": [
        {
            "title": "基本信息",
                "key": "basicInfo",
                "children": [
            {
                "title": "姓名",
                    "key": "name"
            },
            {
                "title": "性别",
                    "key": "gender"
            },
            {
                "title": "国籍",
                    "key": "nation"
            }
            ]
        }
    ]
    }*/
    @ConfElement(name = "customercenter_operation_view_change_log_type")
    private QueryTreeBo viewChangeLogType;


    /**
     * O端身份证正反面查询页面 查询限制
     */
    @ConfElement(name = "customercenter_id_card_photo_query_limit")
    private Map<String, Integer> idCardQueryList = new HashMap<String, Integer>(){
        {put("CARD_PHOTO_QUERY_ALERT_LIMIT",30);put("CUSTOMER_CARD_PHOTO_QUERY_LIMIT",40);}
    };

    /**
     * 注销校验系统
     */
    @ConfElement(name = "${spring.application.name}_check_system_list")
    private List<String> closeCheckSystemList = new ArrayList<>();

    /**
     * 注销校验超时时间
     */
    @ConfElement(name = "${spring.application.name}_close_check_time_out")
    private Integer closeCheckTimeOut;
}
