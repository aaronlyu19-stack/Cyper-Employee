package cn.caijiajia.fundcore.configuration;

import cn.caijiajia.confplus.starter.annotation.AppConf;
import cn.caijiajia.confplus.starter.annotation.ConfElement;
import com.alibaba.fastjson.JSONObject;
import lombok.Getter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author MJC
 * @create 2022/7/27
 * @desc 还款对账配置
 **/
@Getter
@AppConf
public class RepayReconConfig {
    
    @ConfElement(name = "fundcore_recon_need_accum_assetId")
    private List<String> repayReconNeedAccumAssetId = new ArrayList<>();

    @ConfElement(name = "fundcore_recon_skip_update_data_assetId")
    private List<String> skipUpdateDataAssetIdList = new ArrayList<>();

    @ConfElement(name = "fundcore_rp_rc_mr_tra_no_bank")
    private List<String> repayReconMergeRepayTransBank = new ArrayList<>();

    @ConfElement(name = "fundcore_recon_check_rule")
    private Map<String, JSONObject> reconCheckRule = new HashMap<>();

}
