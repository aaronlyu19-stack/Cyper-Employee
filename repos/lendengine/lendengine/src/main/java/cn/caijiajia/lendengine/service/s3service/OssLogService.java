package cn.caijiajia.lendengine.service.s3service;

import cn.caijiajia.lendengine.common.bo.OssLogBO;
import cn.caijiajia.lendengine.common.bo.paging.PagingResult;
import cn.caijiajia.lendengine.service.impl.s3Service.OssLogPagingCon;

import java.util.List;

/**
 * @Auther: handian
 * @Date: 2021/1/13 2:59 下午
 * @Description:
 */
public interface OssLogService {

    /**
     * 分页查询
     *
     * @param con
     * @return
     */
    PagingResult<OssLogBO> getOssLogPageInfo(OssLogPagingCon con);

}
