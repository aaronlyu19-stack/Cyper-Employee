package cn.caijiajia.fundcore.service.recon.reconV2;

import cn.caijiajia.fundcore.bo.reconv2.ReconInitiatorDto;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundrecon.bo.ReconInitiatorBo;
import cn.caijiajia.fundrecon.domain.fundrecon.SubRepayReconExample;
import cn.caijiajia.fundrecon.enums.ReconFileType;
import cn.caijiajia.fundrecon.enums.ReconForceScene;
import cn.caijiajia.fundrecon.mapper.fundrecon.SubRepayReconMapper;
import cn.caijiajia.fundrecon.service.reconv2.ReconInitiator;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;


/**
 * @author liuhai
 * @Date : 2022/7/27
 */
@Slf4j
@Service
public class FundStandardFileRecordService {
    @Autowired
    private ReconInitiator reconInitiator;

    @Autowired
    private SubRepayReconMapper subRepayReconMapper;

    public void recon(ReconInitiatorDto reconInitiatorDto) {

        Boolean isNeedAppointedDay = reconInitiatorDto.getAppointedDay() != null;
        if (StringUtils.isBlank(reconInitiatorDto.getReconOrderDate()) && Boolean.FALSE.equals(isNeedAppointedDay)) {
            reconInitiatorDto.setReconOrderDate(DateUtils.dateToString(DateUtils.addDay(new Date(), reconInitiatorDto.getTimeInterval()), DateStyle.YYYY_MM_DD));
        }

        // 校验对账数据状态，是否需要强制重新对账
        if (reconInitiatorDto.isCheckReconStatus() && checkReconStatus(reconInitiatorDto)) {
            reconInitiatorDto.setForceScene(ReconForceScene.COVER_RECON);
        }

        if (Boolean.FALSE.equals(isNeedAppointedDay)) {
            ReconInitiatorBo reconInitiatorBo = convertReconInitiatorBo(reconInitiatorDto);
            reconInitiator.recon(reconInitiatorBo);
            return;
        }
        reconInitiatorDto.getAppointedDay().forEach(v -> {
            reconInitiatorDto.setReconOrderDate(v);
            ReconInitiatorBo reconInitiatorBo = convertReconInitiatorBo(reconInitiatorDto);
            reconInitiator.recon(reconInitiatorBo);
        });

    }

    /**
     * 检查是否是否有对账异常的数据，设置重新对账
     *
     * @param reconInitiatorDto 对账参数
     * @return 是否有对账异常的数据
     */
    private boolean checkReconStatus(ReconInitiatorDto reconInitiatorDto) {
        // 目前仅对子借据的还款对账做处理
        if ("SUB".equals(reconInitiatorDto.getJointLoanOrderType()) && !ReconFileType.LEND.name().equals(reconInitiatorDto.getReconType().name())) {
            SubRepayReconExample subRepayReconExample = new SubRepayReconExample();
            subRepayReconExample.createCriteria().andFundEqualTo(reconInitiatorDto.getBank())
                    .andSubAssetIdIn(reconInitiatorDto.getSubAssetIds())
                    .andTransDateEqualTo(DateUtils.stringToDate(reconInitiatorDto.getReconOrderDate(), DateStyle.YYYY_MM_DD))
                    .andFlowStatusIn(Lists.newArrayList("E", "I", "P"));
            return subRepayReconMapper.countByExample(subRepayReconExample) > 0;
        }

        return false;
    }


    public ReconInitiatorBo convertReconInitiatorBo(ReconInitiatorDto reconInitiatorDto) {
        return ReconInitiatorBo.builder()
                .assetId(reconInitiatorDto.getAssetId())
                .bank(reconInitiatorDto.getBank())
                .reconOrderDate(DateUtils.stringToDate(reconInitiatorDto.getReconOrderDate(), DateStyle.YYYY_MM_DD))
                .reconOrderDateStr(reconInitiatorDto.getReconOrderDate())
                .reconType(reconInitiatorDto.getReconType())
                .forceScene(reconInitiatorDto.getForceScene())
                .forceBack(reconInitiatorDto.isForceBack())
                .encoding(reconInitiatorDto.getEncoding())
                .maxPeerCount(reconInitiatorDto.getMaxPeerCount())
                .batchSaveSize(reconInitiatorDto.getBatchSaveSize())
                .batchHandleSize(reconInitiatorDto.getBatchHandleSize())
                .threadNum(reconInitiatorDto.getThreadNum())
                .subAssetIds(reconInitiatorDto.getSubAssetIds())
                .jointLoanOrderType(reconInitiatorDto.getJointLoanOrderType())
                .build();

    }
}
