package cn.caijiajia.payment.util;

import cn.caijiajia.payment.domain.dto.BizCodeLogDTO;
import cn.caijiajia.payment.domain.dto.MerchantLogDTO;
import cn.caijiajia.payment.domain.dto.MerchantConfigDTO;
import cn.caijiajia.payment.domain.dto.MerchantIdExtendInfo;
import cn.caijiajia.payment.domain.dto.manage.BizCodeConfig;
import cn.caijiajia.payment.domain.dto.manage.MerchantIdInfo;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MgrLogDTOBuilder {


    public static MerchantLogDTO buildMerchantLogDTO(MerchantIdInfo merchantIdInfo){
        MerchantLogDTO merchantLogDTO = new MerchantLogDTO();
        BeanUtils.copyProperties(merchantIdInfo,merchantLogDTO);
        String merchantConfig = merchantIdInfo.getMerchantConfig();
        if (StringUtils.isNotBlank(merchantConfig)){
            Map<String, MerchantConfigDTO> configInfoMap = JSON.parseObject(merchantConfig,new TypeReference<Map<String, MerchantConfigDTO>>(){});
            merchantLogDTO.setMerchantConfig(configInfoMap);
        }
        String extend = merchantIdInfo.getExtend();
        if (StringUtils.isNotBlank(extend)){
            MerchantIdExtendInfo tMerchantIdExtendInfo = JSON.parseObject(extend, MerchantIdExtendInfo.class);
            BeanUtils.copyProperties(tMerchantIdExtendInfo,merchantLogDTO);
        }
        return merchantLogDTO;
    }

    /**
     *
     * @param bizCodeConfigList 必须是同一个 bizCode 记载的多条记录
     * @return
     */
    public static Map<String,BizCodeLogDTO> buildBizCodeLogDTOMap(List<BizCodeConfig> bizCodeConfigList){
        Map<String,BizCodeLogDTO> result = new HashMap<>(bizCodeConfigList.size());
        if (CollectionUtil.isEmpty(bizCodeConfigList)){
            return result;
        }
        for (BizCodeConfig bizCodeConfig : bizCodeConfigList) {
            BizCodeLogDTO bizCodeLogDTO = new BizCodeLogDTO();
            BeanUtils.copyProperties(bizCodeConfig,bizCodeLogDTO);
            BizCodeConfig.ShareMerchInfos shareMerchInfos = bizCodeConfig.getShareMerchInfos();
            if (ObjectUtils.isNotEmpty(shareMerchInfos)
                    && (CollectionUtil.isNotEmpty(shareMerchInfos.getMulShareInfos()) || CollectionUtil.isNotEmpty(shareMerchInfos.getJointMerchPayConfigInfoList()))){
                String shareMerchInfosJson = JSON.toJSONString(shareMerchInfos);
                BizCodeLogDTO.ShareMerchInfos shareMerchInfos1 = JSON.parseObject(shareMerchInfosJson,BizCodeLogDTO.ShareMerchInfos.class);
                bizCodeLogDTO.setShareMerchInfos(shareMerchInfos1);
            }
            bizCodeLogDTO.setExtend(JSON.toJSONString(bizCodeConfig.getExtend()));
            bizCodeLogDTO.setShareMerch(bizCodeConfig.isShareMerch());
            bizCodeLogDTO.setJointMerch(bizCodeConfig.isJointMerch());
            result.put(String.valueOf(bizCodeLogDTO.getId()),bizCodeLogDTO);
        }
        return result;
    }


}
