package cn.caijiajia.payment.service.merchpay.convert;

import cn.caijiajia.payment.common.req.JointMerchPayDetail;
import cn.caijiajia.payment.domain.bo.common.TransLogInfo;
import cn.caijiajia.payment.repository.dto.TransShareLogXdPo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 分账记录转换器
 *
 * @author caijiajia
 * @date 2024/05/20
 */
@Component
@Mapper(componentModel = "spring", uses = {TransShareLogInfoConverter.class})
public interface TransShareLogInfoConverter {

    /**
     * 组装分账记录信息
     *
     * @param jointMerchPayDetailList 联合贷交易明细信息
     * @param transLogInfoDB          交易日志
     * @return 联合付款明细
     */
    default List<TransShareLogXdPo> mappingListTransShareLogBo2Do(List<JointMerchPayDetail> jointMerchPayDetailList, TransLogInfo transLogInfoDB) {
        return jointMerchPayDetailList.stream()
                .map(jointMerchPayDetail -> mappingTransShareLogBo2Do(jointMerchPayDetail, transLogInfoDB))
                .collect(Collectors.toList());
    }

    /**
     * 组装分账记录信息
     *
     * @param jointMerchPayDetail 联合贷交易明细信息
     * @param transLogInfoDB      交易日志
     * @return 联合付款明细
     */
    @Mapping(source = "transLogInfoDB.uid", target = "uid")
    @Mapping(source = "transLogInfoDB.merchId", target = "memberId")
    @Mapping(source = "transLogInfoDB.transSerial", target = "transSerial")
    @Mapping(source = "transLogInfoDB.transType", target = "transType")
    @Mapping(source = "transLogInfoDB.thirdPartyChannel", target = "thirdPartyChannel")
    @Mapping(source = "transLogInfoDB.realChannel", target = "realChannel")
    @Mapping(source = "transLogInfoDB.bizCode", target = "bizCode")
    @Mapping(source = "transLogInfoDB.merchDate", target = "merchDate")
    @Mapping(source = "jointMerchPayDetail.merchantId", target = "shareMemberId")
    @Mapping(source = "jointMerchPayDetail.amount", target = "shareAmount")
    @Mapping(source = "transLogInfoDB.entityType", target = "entityType")
    @Mapping(source = "transLogInfoDB.result", target = "shareStatus")
    @Mapping(source = "transLogInfoDB.merchSerial", target = "merchSerial")
    TransShareLogXdPo mappingTransShareLogBo2Do(JointMerchPayDetail jointMerchPayDetail, TransLogInfo transLogInfoDB);

}
