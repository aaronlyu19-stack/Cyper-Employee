package cn.caijiajia.hbloandeal.util;

import cn.caijiajia.hbloandeal.bo.SpreadsheetResultBo;
import cn.caijiajia.hbloandeal.bo.StageBo;
import cn.caijiajia.lendengine.common.bo.CouponBo;
import com.google.common.collect.Lists;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * @ClassName LendEngineUtils
 * @Author wangzhenbin
 * @Date 2019/3/18 11:28 AM
 * @Version 1.0
 **/
@Service
public class LendEngineUtils {

    static <S, T> List<T> convertByMapper(Collection<S> sources, Class<T> clazz, ModelMapper modelMapper) {
        if (sources == null)
            return null;

        if (sources.size() == 0)
            return Collections.emptyList();
        List<T> result = new ArrayList<>(sources.size());
        for (S s : sources) {
            result.add(modelMapper.map(s, clazz));
        }

        return result;
    }

    public List<StageBo> buildStageBoList(List<cn.caijiajia.lendengine.common.bo.StageBo> leStageBoList) {
        List<StageBo> rtnList = Lists.newArrayList();
        if (CollectionUtils.isEmpty(leStageBoList)) {
            return rtnList;
        }
        for (cn.caijiajia.lendengine.common.bo.StageBo leStageBo : leStageBoList) {
            StageBo stageBo = new StageBo();
            stageBo.setKey(leStageBo.getStage().toString());
            stageBo.setText(leStageBo.getText());
            stageBo.setDefaultFlag(leStageBo.isDefaultStage());
            stageBo.setEnable(leStageBo.isEnable());
            stageBo.setGroupId(leStageBo.getGroupId());
            rtnList.add(stageBo);
        }
        return rtnList;
    }

    public List<SpreadsheetResultBo.CouponInfo> buildCouponBo(List<CouponBo> leCouponBoList) {
        SpreadsheetResultBo result = new SpreadsheetResultBo();
        List<SpreadsheetResultBo.CouponInfo> rtnList = Lists.newArrayList();
        if (CollectionUtils.isEmpty(leCouponBoList)) {
            return rtnList;
        }
        for (CouponBo leCouponBo : leCouponBoList) {
            SpreadsheetResultBo.CouponInfo couponBo = result.new CouponInfo();
            couponBo.setActionName(leCouponBo.getActionName());
            couponBo.setApproachExpired(leCouponBo.getApproachExpired());
            couponBo.setCampaignCode(leCouponBo.getCampaignCode());
            couponBo.setCampaignName(leCouponBo.getCampaignName());
            couponBo.setCouponId(leCouponBo.getCouponId());
            couponBo.setDesp(leCouponBo.getDesp());
            couponBo.setDisableMsg(leCouponBo.getDisableMsg());
            couponBo.setEffective(leCouponBo.isEffective());
            couponBo.setEffectiveFrom(leCouponBo.getEffectiveFrom());
            couponBo.setEffectiveTimeslot(leCouponBo.getEffectiveTimeslot());
            couponBo.setEffectiveTo(leCouponBo.getEffectiveTo());
            couponBo.setFee(leCouponBo.getFee());
            couponBo.setFeeRate(leCouponBo.getFeeRate());
            couponBo.setJumpUrl(leCouponBo.getJumpUrl());
            couponBo.setName(leCouponBo.getName());
            couponBo.setReqId(leCouponBo.getReqId());
            couponBo.setStageAmount(leCouponBo.getStageAmount());
            couponBo.setStatus(leCouponBo.getStatus());
            couponBo.setType(leCouponBo.getType());
            couponBo.setUseConditions(leCouponBo.getUseConditions());
            couponBo.setValue(leCouponBo.getValue());
            couponBo.setValueStr(leCouponBo.getValueStr());
            couponBo.setSubTitle(leCouponBo.getSubTitle());
            couponBo.setMainTitle(leCouponBo.getMainTitle());
            rtnList.add(couponBo);
        }
        return rtnList;
    }
}
