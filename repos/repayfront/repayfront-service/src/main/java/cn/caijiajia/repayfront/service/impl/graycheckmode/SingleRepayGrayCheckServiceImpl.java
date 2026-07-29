package cn.caijiajia.repayfront.service.impl.graycheckmode;

import cn.caijiajia.repayfront.common.enums.RepayGrayCheckMode;
import cn.caijiajia.repayfront.common.vo.ErrorResponseConstants;
import cn.caijiajia.repayfront.common.vo.RefusedRepayPlanVo;
import cn.caijiajia.repayfront.common.vo.RepayOrderVo;
import cn.caijiajia.repayfront.common.vo.StagePlanVo;
import cn.caijiajia.repayfront.configuration.Configs;
import cn.caijiajia.repayfront.configuration.dto.GrayCheckModeConfig;
import cn.caijiajia.repayfront.exception.RepayFrontBizException;
import cn.caijiajia.repayfront.service.IGrayCheckModeService;
import cn.caijiajia.tradeorder.common.resp.stageorder.StagePlanDom;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <pre>
 * 单期还款
 * 未还分期首期
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/3/5
 */
@Slf4j
@Service
public class SingleRepayGrayCheckServiceImpl extends BaseGrayCheckModeService implements IGrayCheckModeService {

    @Autowired
    private Configs configs;

    @Override
    public String checkMode() {
        return RepayGrayCheckMode.SINGLE_REPAY.name();
    }

    @Override
    public RepayOrderVo buildRepayOrderByMode(RepayOrderVo repayOrderSource, Map<String, List<StagePlanDom>> stagePlanDomGroup) {
        // 深拷贝一个新对象,原对象聚合结果时需要
        RepayOrderVo repayOrderVo = super.copy(repayOrderSource);
        final List<StagePlanVo> stagePlanVos = repayOrderVo.getStagePlanVos();
        final List<StagePlanDom> stagePlanDoms = stagePlanDomGroup.get(repayOrderVo.getOrderNo());
        if (CollectionUtils.isEmpty(stagePlanDoms)) {
            throw new RepayFrontBizException(ErrorResponseConstants.GRAY_CHECK_MODE_PARAM_ERROR);
        }
        final StagePlanDom minStagePlanDom = stagePlanDoms.stream().filter(stagePlanDom -> stagePlanDom.getCurrStage() != null).min(Comparator.comparing(StagePlanDom::getCurrStage)).orElse(null);
        if (minStagePlanDom == null) {
            throw new RepayFrontBizException(ErrorResponseConstants.GRAY_CHECK_MODE_PARAM_ERROR);
        }
        // 单期还款只取剩余未还首期即可
        final List<StagePlanVo> firstStagePlanVos = stagePlanVos.stream()
                .filter(stagePlanVo -> stagePlanVo.getStageNo().equals(minStagePlanDom.getCurrStage()))
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(firstStagePlanVos)) {
            throw new RepayFrontBizException(ErrorResponseConstants.GRAY_CHECK_MODE_PARAM_ERROR);
        }
        repayOrderVo.setStagePlanVos(firstStagePlanVos);
        final GrayCheckModeConfig grayCheckModeConfig = configs.getGrayCheckModeConfig();
        if (grayCheckModeConfig.isPrintLog()) {
            log.info("SINGLE_REPAY buildRepayOrderByMode: {}", JSON.toJSONString(repayOrderVo));
        }
        return repayOrderVo;
    }

}
