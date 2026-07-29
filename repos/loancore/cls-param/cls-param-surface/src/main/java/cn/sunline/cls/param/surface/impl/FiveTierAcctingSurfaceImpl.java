package cn.sunline.cls.param.surface.impl;


import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cn.sunline.cls.param.def.FiveTierAccting;
import cn.sunline.cls.param.enums.FiveTier;
import cn.sunline.cls.param.service.ParameterFacility;
import cn.sunline.cls.param.surface.IFiveTierAcctingSurface;
import cn.sunline.cls.param.surface.api.protocol.item.FiveTierAcctingItem;
import cn.sunline.common.exception.ProcessException;

/**
 * 减值计提接口实现类
 *
 * @author huangzewen 13051121985 2017年9月12日 下午17点23分
 */
@Service
@Transactional
public class FiveTierAcctingSurfaceImpl  implements IFiveTierAcctingSurface {
    private Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private ParameterFacility parameterFacility;

    /**
     * 查询减值计提
     *
     * @author huangzewen 13051121985 2017年9月12日 下午17点38分
     * @return
     */
    @Override
    public Map<FiveTier, BigDecimal> getFiveTierAccting() {
        FiveTierAccting fiveTierAccting = parameterFacility.retrieveParameterObject(ParameterFacility.GLOBAL_KEY,
                FiveTierAccting.class);
        if (null == fiveTierAccting)
            return null;
        return fiveTierAccting.fiveTierAcctingRateMap;
    }

    /**
     * 保存和更新减值计提
     *
     * @author huangzewen 13051121985 2017年9月12日 下午17点38分
     * @param fiveTierAcctingItem
     */
    @Override
    public String edit(FiveTierAcctingItem item) throws Exception{
        logger.debug("更新fiveTierAccting");
        try {
            String message = "更新失败";
            FiveTierAccting fiveTierAccting = parameterFacility.retrieveParameterObject(ParameterFacility.GLOBAL_KEY,
                    FiveTierAccting.class);
            if (fiveTierAccting == null) {
                fiveTierAccting = new FiveTierAccting();
                fiveTierAccting.fiveTierAcctingRateMap = this.caseFiveTierAccting(item.getFiveTierAcctingRateMap());
                parameterFacility.addNewParameter(ParameterFacility.GLOBAL_KEY, "减值计提", fiveTierAccting);
                message = "更新成功！";
                logger.debug("新增成功！");
            } else {
                fiveTierAccting = this.setValues(fiveTierAccting, item);
                parameterFacility.updateParameterObject(ParameterFacility.GLOBAL_KEY, "减值计提", fiveTierAccting);
                message = "更新成功！";
                logger.debug("更新成功！");
            }
            return message;
        } catch (Exception e) {
            logger.debug("更新减息计提失败，原因："+e.getMessage());
            throw new ProcessException("更新失败，请联系管理员！");
        }

    }

    /**
     * 赋值减值计提
     *
     * @author huangzewen 13051121985 2017年9月12日 下午17点38分
     * @param fiveTierAcctingItem
     */
    private FiveTierAccting setValues(FiveTierAccting fiveTierAccting, FiveTierAcctingItem item) {
        fiveTierAccting.fiveTierAcctingRateMap = this.caseFiveTierAccting(item.getFiveTierAcctingRateMap());
        return fiveTierAccting;
    }

    /**
     * 转换
     *
     * @param fiveTierAccting
     * @return
     */
    private Map<FiveTier, BigDecimal> caseFiveTierAccting(Map<String, String> fiveTierAccting) {
        if (fiveTierAccting != null) {
            Map<String, String> MapJson = fiveTierAccting;
            Map<FiveTier, BigDecimal> map = new LinkedHashMap<FiveTier, BigDecimal>();
            for (String key : MapJson.keySet()) {
                map.put(FiveTier.valueOf(key), BigDecimal.valueOf(Double.valueOf(MapJson.get(key))));
            }
            return map;
        } else {
            return null;
        }
    }



//	/**
//	 * 转化减值计提
//	 *
//	 * @author huangzewen 13051121985 2017年9月12日 下午17点38分
//	 * @param fiveTierAcctingItem
//	 */
//	private FiveTierAcctingItem conversionToPage(FiveTierAccting fiveTierAccting) {
//		FiveTierAcctingItem item = new FiveTierAcctingItem();
//		// item.setFiveTierAcctingRateMap(fiveTierAccting.fiveTierAcctingRateMap);
//		return item;
//	}


}
