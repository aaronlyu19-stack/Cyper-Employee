package cn.caijiajia.payment.service.cbs;

import cn.caijiajia.payment.common.req.CbsQueryRequest;
import cn.caijiajia.payment.common.resp.CbsCnapsInfoVO;
import cn.caijiajia.payment.repository.dto.CbsCnapsInfo;
import cn.caijiajia.payment.repository.manager.master.impl.CbsCnapsInfoRepo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * CBS联行号查询服务
 * 负责联行号数据的分页查询和数据转换
 *
 * @author CBS System
 * @date 2026-02-03
 */
@Slf4j
@Service
public class CbsQueryService {

    @Autowired
    private CbsCnapsInfoRepo cbsCnapsInfoRepo;

    @Autowired
    private CbsCnapsInfoConverter cbsCnapsInfoConverter;

    /**
     * 分页查询联行号数据
     *
     * @param request 查询请求
     * @return 联行号数据列表
     */
    public List<CbsCnapsInfoVO> queryByLastId(CbsQueryRequest request) {
        log.info("CBS查询开始，lastId={}, limit={}, beginUpdatedAt={}, isDeleted={}", request.getLastId(), request.getLimit(), request.getBeginUpdatedAt(), request.getIsDeleted());

        // 查询数据
        List<CbsCnapsInfo> result = cbsCnapsInfoRepo.selectByLastId(
            request.getLastId(),
            request.getLimit(),
            request.getBeginUpdatedAt(),
            request.getIsDeleted()
        );

        log.info("CBS查询完成，返回数据条数={}", result == null ? 0 : result.size());

        // 转换为VO
        return cbsCnapsInfoConverter.toVOList(result);
    }
}
