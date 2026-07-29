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

/**
 * <pre>
 * 多期结清
 * 全部未还分期
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/3/5
 */
@Slf4j
@Service
public class MultiSettleGrayCheckServiceImpl implements IGrayCheckModeService {

    @Autowired
    private Configs configs;

    @Override
    public String checkMode() {
        return RepayGrayCheckMode.MULTI_SETTLE.name();
    }

    @Override
    public RepayOrderVo buildRepayOrderByMode(RepayOrderVo repayOrderSource, Map<String, List<StagePlanDom>> stagePlanDomGroup) {
        final List<StagePlanVo> stagePlanVos = repayOrderSource.getStagePlanVos();
        final List<StagePlanDom> stagePlanDoms = stagePlanDomGroup.get(repayOrderSource.getOrderNo());
        if (CollectionUtils.isEmpty(stagePlanDoms)) {
            throw new RepayFrontBizException(ErrorResponseConstants.GRAY_CHECK_MODE_PARAM_ERROR);
        }
        // 多期结清校验分期包含第一期和最后一期即可
        final StagePlanDom maxStagePlanDom = stagePlanDoms.stream().filter(stagePlanDom -> stagePlanDom.getCurrStage() != null).max(Comparator.comparing(StagePlanDom::getCurrStage)).orElse(null);
        final StagePlanDom minStagePlanDom = stagePlanDoms.stream().filter(stagePlanDom -> stagePlanDom.getCurrStage() != null).min(Comparator.comparing(StagePlanDom::getCurrStage)).orElse(null);
        if (maxStagePlanDom == null || minStagePlanDom == null) {
            throw new RepayFrontBizException(ErrorResponseConstants.GRAY_CHECK_MODE_PARAM_ERROR);
        }
        final boolean maxNoneMatch = stagePlanVos.stream().noneMatch(stagePlanVo -> stagePlanVo.getStageNo().equals(maxStagePlanDom.getCurrStage()));
        final boolean minNoneMatch = stagePlanVos.stream().noneMatch(stagePlanVo -> stagePlanVo.getStageNo().equals(minStagePlanDom.getCurrStage()));
        if (maxNoneMatch || minNoneMatch) {
            throw new RepayFrontBizException(ErrorResponseConstants.GRAY_CHECK_MODE_PARAM_ERROR);
        }
        final GrayCheckModeConfig grayCheckModeConfig = configs.getGrayCheckModeConfig();
        if (grayCheckModeConfig.isPrintLog()) {
            log.info("MULTI_SETTLE buildRepayOrderByMode: {}", JSON.toJSONString(repayOrderSource));
        }
        return repayOrderSource;
    }
}
