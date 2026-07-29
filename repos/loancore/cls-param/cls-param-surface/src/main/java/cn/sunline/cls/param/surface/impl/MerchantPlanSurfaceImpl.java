package cn.sunline.cls.param.surface.impl;

import cn.sunline.cls.param.def.MerchantPartner;
import cn.sunline.cls.param.def.MerchantPlan;
import cn.sunline.cls.param.service.ParameterFacility;
import cn.sunline.cls.param.surface.MerchantPlanSurface;
import cn.sunline.cls.param.surface.api.protocol.item.MerchantPlanItem;
import cn.sunline.common.shared.query.FetchRequest;
import cn.sunline.common.shared.query.FetchResponse;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 参数 Surface 实现类
 * </p>
 *
 * @version 1.0 2019-05-14 修改内容:初版
 */
@Service
public class MerchantPlanSurfaceImpl implements MerchantPlanSurface {

    Logger logger = LoggerFactory.getLogger(this.getClass());

    @PersistenceContext(unitName = "default")
    private EntityManager em;

    @Autowired
    private ParameterFacility facility;

    @Override
    public FetchResponse<?> getFetchResponst(FetchRequest request, Class<?> clazz) throws Exception {
        //获取真实数据
        List<MerchantPlan> planList = facility.retrieveParameterObjectList(MerchantPlan.class);
        //创建返回对象
        List<MerchantPlanItem> planItems = new ArrayList<>();
        if (null != planList && planList.size() > 0) {
            for (MerchantPlan merchanList : planList) {
                if (StringUtils.isNotBlank(request.getParameter("merchantPlanCd")) && !merchanList.merchantPlanCd.contains(request.getParameter("merchantPlanCd").trim()))
                    continue;
                MerchantPlanItem item = conversionToPage(merchanList);
                planItems.add(item);
            }
        }
        FetchResponse<MerchantPlanItem> fetch=new FetchResponse<>();
        fetch.setRows(planItems);
        fetch.setTotal(planItems.size());
        return fetch;

    }

    @Override
    public MerchantPlan queryByMerchantPlanItemCd(String merchantPlanCd) {
        return facility.retrieveParameterObject(merchantPlanCd, MerchantPlan.class);
    }


    @Override
    public void save(MerchantPlanItem merchantPlan) {
        MerchantPlan cm = new MerchantPlan();
        this.SetValues(cm, merchantPlan, true);
        facility.addNewParameter(merchantPlan.getMerchantPlanCd(), cm.merchantPlanName, cm);
    }

    @Override
    public void edit(MerchantPlanItem merchantPlan) {
        MerchantPlan cm = facility.retrieveParameterObject(merchantPlan.getMerchantPlanCd(),
                MerchantPlan.class);
        this.SetValues(cm, merchantPlan, false);
        facility.updateParameterObject(merchantPlan.getMerchantPlanCd(), cm.merchantPlanName, cm);
    }

    @Override
    public void del(List<String> merchantPlanCds) {
        if (merchantPlanCds.size() > 0 && merchantPlanCds != null) {
            for (String string : merchantPlanCds) {
                logger.debug("删除渠道参数:[{}]", string);
                facility.deleteParameterObject(string, MerchantPlan.class);
            }
        } else {
            logger.debug("沒有要删除渠道参数...");
        }
    }

    /**
     * 根据ID查询商户信息
     */
    @Override
    public MerchantPlanItem queryMerchantPlanItemForEdit(String merchantPlanCd) {
        MerchantPlan merchantPlan = queryByMerchantPlanItemCd(merchantPlanCd);
        MerchantPlanItem merchantPlanItem = new MerchantPlanItem();
        merchantPlanItem.setMerchantPlanCd(merchantPlan.merchantPlanCd);
        merchantPlanItem.setDescription(merchantPlan.description);
        merchantPlanItem.setMerchantPlanName(merchantPlan.merchantPlanName);
        merchantPlanItem.setStatus(merchantPlan.status);
        return merchantPlanItem;
    }

    @Override
    public Map<String, String> getMerchantCodeAndNameMap() {
        List<MerchantPartner> list = facility.retrieveParameterObjectList(MerchantPartner.class);
        Map<String, String> map = new HashMap<String, String>();
        if (list.size() > 0) {
            for (MerchantPartner mer : list) {
                map.put(mer.merPartnerCd, mer.merPartnerName);
            }
        }
        return map;

    }
    private MerchantPlanItem conversionToPage(MerchantPlan merchan) {
        MerchantPlanItem item = new MerchantPlanItem();

        item.setMerchantPlanCd(merchan.merchantPlanCd);
        item.setMerchantPlanName(merchan.merchantPlanName);
        item.setDescription(merchan.description);
        item.setStatus(merchan.status);
        return item;
    }


    private MerchantPlan SetValues(MerchantPlan mp, MerchantPlanItem mpI, Boolean isAdd) {
        if (isAdd) {
            mp.merchantPlanCd = mpI.getMerchantPlanCd();
        }
        mp.description = mpI.getDescription();
        mp.merchantPlanName = mpI.getMerchantPlanName();
        mp.status = mpI.getStatus();
        return mp;
    }

    @Override
    public Map<String, String> getSelectMerchantPlanData() {
        Map<String, String> res = new HashMap<String, String>();
        List<MerchantPlan> list = facility.retrieveParameterObjectList(MerchantPlan.class);
        if (list != null && list.size() > 0) {
            for (MerchantPlan cm : list) {
                res.put(cm.merchantPlanCd, cm.merchantPlanName);
            }
        }
        return res;
    }

}
