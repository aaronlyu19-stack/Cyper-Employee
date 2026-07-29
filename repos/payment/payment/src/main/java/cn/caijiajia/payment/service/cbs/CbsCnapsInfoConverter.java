package cn.caijiajia.payment.service.cbs;

import cn.caijiajia.payment.common.resp.CbsCnapsInfoVO;
import cn.caijiajia.payment.repository.dto.CbsCnapsInfo;
import org.mapstruct.Mapper;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * CBS联行号信息转换器
 *
 * @author CBS System
 * @date 2026-02-03
 */
@Component
@Mapper(componentModel = "spring")
public interface CbsCnapsInfoConverter {

    /**
     * 转换为VO
     *
     * @param info 联行号信息
     * @return VO对象
     */
    CbsCnapsInfoVO toVO(CbsCnapsInfo info);

    /**
     * 转换为VO列表
     *
     * @param list 联行号信息列表
     * @return VO列表
     */
    List<CbsCnapsInfoVO> toVOList(List<CbsCnapsInfo> list);
}
