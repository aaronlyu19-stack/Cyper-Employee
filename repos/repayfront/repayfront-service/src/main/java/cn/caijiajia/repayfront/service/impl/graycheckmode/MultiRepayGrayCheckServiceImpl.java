package cn.caijiajia.repayfront.service.impl.graycheckmode;

import cn.caijiajia.repayfront.common.enums.RepayGrayCheckMode;
import cn.caijiajia.repayfront.common.vo.ErrorResponseConstants;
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
 * 多期还款
 * 排除最后一期的剩余多期
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/3/5
 */
@Slf4j
@Service
public class MultiRepayGrayCheckServiceImpl extends BaseGrayCheckModeService implements IGrayCheckModeService {

    @Autowired
    private Configs configs;

    @Override
    public String checkMode() {
        return RepayGrayCheckMode.MULTI_REPAY.name();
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
        // 多期还款排除最后一期待还分期
        final StagePlanDom maxStagePlanDom = stagePlanDoms.stream().filter(stagePlanDom -> stagePlanDom.getCurrStage() != null).max(Comparator.comparing(StagePlanDom::getCurrStage)).orElse(null);
        if (maxStagePlanDom == null) {
            throw new RepayFrontBizException(ErrorResponseConstants.GRAY_CHECK_MODE_PARAM_ERROR);
        }
        final List<StagePlanVo> stagePlanVoList = stagePlanVos.stream()
                .filter(stagePlanVo -> !stagePlanVo.getStageNo().equals(maxStagePlanDom.getCurrStage()))
                .collect(Collectors.toList());
        // 校验分期是否满足条件
        if (CollectionUtils.isEmpty(stagePlanVoList) || stagePlanVoList.size() <= 1) {
            throw new RepayFrontBizException(ErrorResponseConstants.GRAY_CHECK_MODE_PARAM_ERROR);
        }
        repayOrderVo.setStagePlanVos(stagePlanVoList);
        final GrayCheckModeConfig grayCheckModeConfig = configs.getGrayCheckModeConfig();
        if (grayCheckModeConfig.isPrintLog()) {
            log.info("MULTI_REPAY buildRepayOrderByMode: {}", JSON.toJSONString(repayOrderVo));
        }
        return repayOrderVo;
    }
}
