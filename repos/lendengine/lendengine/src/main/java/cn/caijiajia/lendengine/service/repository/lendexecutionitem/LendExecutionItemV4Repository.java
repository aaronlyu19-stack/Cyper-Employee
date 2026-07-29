package cn.caijiajia.lendengine.service.repository.lendexecutionitem;

import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.service.lend.bo.LendApplyInput;
import cn.caijiajia.lendengine.service.lend.v4.dto.bo.LendRiskBlockOutputForLendMatch;
import cn.caijiajia.lendengine.service.lend.v4.dto.bo.LendRiskBlockOutputForLendSubmit;
import cn.caijiajia.lendengine.service.lend.v4.dto.input.LendMatchV2Input;
import cn.caijiajia.lendfacade.domain.LendExecutionItem;
import cn.caijiajia.lendfacade.domain.LendMatchSerial;
import cn.caijiajia.lendfacade.domain.LendMatchSerialExample;
import cn.caijiajia.lendfacade.mapper.LendExecutionItemMapper;
import cn.caijiajia.lendfacade.mapper.LendMatchSerialMapper;
import com.google.common.base.Preconditions;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import static cn.caijiajia.lendengine.service.repository.lendexecutionitem.LendExecutionItemV4Builder.*;

/**
 * @author limingliang
 */
@Slf4j
@Repository
public class LendExecutionItemV4Repository {

    @Autowired
    @Qualifier("asyncSaveMatchLogThreadPoolExecutor")
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;

    @Autowired
    private LendMatchSerialMapper lendRouteSerialMapper;

    @Autowired
    private LendExecutionItemMapper lendExecutionItemMapper;

    public void saveRiskExecutionItemForLendMatchV2(LendRiskBlockOutputForLendMatch lendRiskBlockOutput, LendMatchV2Input lendMatchV2Input) {
        try {
            threadPoolTaskExecutor.execute(() -> {
                try {
                    // 查询流水号是否存在，存在则不进行更新存储（trylend异步情况下可能会存在两次调用lendMatch）
                    LendMatchSerial lendMatchSerial = getLendMatchSerial(lendMatchV2Input.getBizSerial());
                    if (Objects.isNull(lendMatchSerial)) {
                        LendMatchSerial lendRouteSerial = buildLendRouteSerialV4(lendRiskBlockOutput, lendMatchV2Input);
                        List<LendExecutionItem> lendSupplementItems = buildLendExecutionItemList(lendRiskBlockOutput, lendMatchV2Input);
                        lendRouteSerialMapper.insertSelective(lendRouteSerial);
                        lendSupplementItems.forEach(supplementItem -> lendExecutionItemMapper.insertSelective(supplementItem));
                    }
                } catch (Exception e) {
                    LELog.warn(log, e, () -> "持久化风险阻断及补件信息「LendMatchV2」发生异常");
                }
            });
        } catch (Exception e) {
            LELog.warn(log, e, () -> "持久化风险阻断及补件信息「LendMatchV2」发生异常");
        }
    }

    /**
     * 根据流水号信息查询LendMatchSerial记录
     *
     * @param bizSerial 借款流水号
     * @return LendMatchSerial
     */
    private LendMatchSerial getLendMatchSerial(String bizSerial) {
        if (StringUtils.isBlank(bizSerial)) {
            return null;
        }
        LendMatchSerialExample example = new LendMatchSerialExample();
        example.createCriteria().andBizSerialEqualTo(bizSerial);
        List<LendMatchSerial> lendMatchSerialList = lendRouteSerialMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(lendMatchSerialList)) {
            return null;
        }
        return lendMatchSerialList.get(0);
    }

    public void saveExecutionItemForLendSubmit(LendRiskBlockOutputForLendSubmit lendBlockOutput, LendApplyInput lendApplyInput) {
        try {
            threadPoolTaskExecutor.execute(() -> {
                try {
                    updateLendMatchSerial(lendBlockOutput, lendApplyInput);
                    List<LendExecutionItem> lendSupplementItems = buildLendExecutionItemList(lendBlockOutput, lendApplyInput);
                    lendSupplementItems.stream()
                            .forEach(supplementItem -> lendExecutionItemMapper.insertSelective(supplementItem));
                } catch (Exception e) {
                    LELog.warn(log, e, () -> "持久化风险阻断及补件信息「LendSubmit」发生异常");
                }
            });
        } catch (Exception e) {
            LELog.warn(log, e, () -> "持久化风险阻断及补件信息「LendSubmit」发生异常");
        }
    }

    private void updateLendMatchSerial(LendRiskBlockOutputForLendSubmit lendBlockOutput, LendApplyInput lendApplyInput) {
        LendMatchSerialExample example = new LendMatchSerialExample();
        example.createCriteria()
                .andBizSerialEqualTo(Preconditions.checkNotNull(lendApplyInput.getBizSerial()));
        Optional<LendMatchSerial> lendMatchSerialOptional = resolveLendMatchSerial(example);
        if (lendMatchSerialOptional.isPresent()) {
            LendExecutionItemV4Builder.assembleLendRouteSerialForLendSubmit(lendMatchSerialOptional.get(), lendBlockOutput, lendApplyInput);
            lendRouteSerialMapper.updateByExampleWithBLOBs(lendMatchSerialOptional.get(), example);
        } else {
            LendMatchSerial lendMatchSerial = buildLendRouteSerialForLendSubmit(lendBlockOutput, lendApplyInput);
            lendRouteSerialMapper.insertSelective(lendMatchSerial);
        }
    }

    private Optional<LendMatchSerial> resolveLendMatchSerial(LendMatchSerialExample example) {
        List<LendMatchSerial> lendMatchSerialList = lendRouteSerialMapper.selectByExampleWithBLOBs(example);
        if (CollectionUtils.isEmpty(lendMatchSerialList)) {
            return Optional.empty();
        }
        return Optional.of(lendMatchSerialList.get(0));
    }
}
