package cn.caijiajia.fundcore.configuration;

import cn.caijiajia.confplus.starter.annotation.AppConf;
import cn.caijiajia.confplus.starter.annotation.ConfElement;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.config.EsignParamsExpressionBo;
import lombok.Getter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 征信配置
 *
 * @Author wangjingyuan
 * @Date 2019-06-20 11:50
 * @Version 1.0
 **/
@Getter
@AppConf
public class ESignConfigs {

    /**
     * 资方所需生成合同配置
     */
    @ConfElement(name = "fundcore_bank_esign_mapping")
    private Map<String, EsignConfig.BankEsignMapping> eSignMappings;

    /**
     * 资方生成合同配置
     */
    @ConfElement(name = "fundcore_bank_esign_info")
    private Map<String, EsignConfig.BankEsignInfo> eSignInfos;

    /**
     * 协议模板配置
     */
    @ConfElement(name = "fundcore_esign_template")
    private Map<String, Map<String,String>> esignTemplate;

    /**
     * 分阶段需要通过接口方式传输给资方的协议
     */
    @ConfElement(name = "fundcore_bank_esign_interface_trans")
    private Map<String, EsignConfig.BankEsignInterfaceTrans> esignInterfaceTrans;

    /**
     * 修改资方的订单重新生成协议
     */
    @ConfElement(name = "fundcore_bank_esign_to_init")
    private Map<String, List<String>> esignStageOrder;

    /**
     * 生成协议参数配置, key是协议别名，value配置参考取数
     */
    @ConfElement(name = "fundcore_bank_esign_params_mapping")
    private Map<String, EsignParamsExpressionBo> esignParams = new HashMap<>();

    /**
     * 协议对账资方列表
     */
    @ConfElement(name = "esign_recon_funds")
    private List<String> esignReconFunds = new ArrayList<>();

    /**
     * 无差别推送协议（包含失败订单）
     */
    @ConfElement(name = "esign_order_by_hb_status")
    private List<String> esignOrderbyHbStatus = new ArrayList<>();
}
