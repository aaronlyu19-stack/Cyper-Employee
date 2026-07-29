package cn.caijiajia.lendengine.service.impl.s3Service;

import cn.caijiajia.lendengine.common.bo.OssLogBO;
import cn.caijiajia.lendengine.common.bo.paging.PagingResult;
import cn.caijiajia.lendengine.common.constant.LendRouteWayEnum;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.domain.TOssLog;
import cn.caijiajia.lendengine.mapper.TOssLogMapper;
import cn.caijiajia.lendengine.service.s3service.OssLogService;
import cn.caijiajia.tradecommon.tradeutil.ConvertUtils;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * @Auther: handian
 * @Date: 2021/1/13 3:06 下午
 * @Description:
 */
@Service
@Slf4j
public class OssLogServiceImpl implements OssLogService {

    @Autowired
    private TOssLogMapper tOssLogMapper;

    @Autowired
    private ModelMapper modelMapper;


    /**
     * 分页查询
     *
     * @param con
     * @return
     */
    @Override
    public PagingResult<OssLogBO> getOssLogPageInfo(OssLogPagingCon con) {

        final Map<String, Object> params = Maps.newHashMap();
        params.put("uid", con.getUid());
        params.put("startDate", con.getStartDate());
        params.put("endDate", con.getEndDate());
        params.put("result", con.getResult());
        params.put("type", con.getType());
        params.put("orderBy", con.getOrderBy());
        params.put("orderDirection", con.getOrderDirection());

        PageInfo<TOssLog> pageInfo = PageHelper.startPage(con.getPage(),
                con.getPageSize()).doSelectPageInfo(() -> tOssLogMapper.selectPageInfo(params));
        PagingResult<OssLogBO> pagingResult = new PagingResult<>();
        List<OssLogBO> ossLogBOS = ConvertUtils.convertByMapper(pageInfo.getList(),
                OssLogBO.class, modelMapper);
        //枚举转换中文
        try {
            ossLogBOS.forEach(tOssLog -> {
                tOssLog.setBizType(tOssLog.getBizType() == null ?
                        null : BizTypeCode.valueOf(tOssLog.getBizType()).getCaption());
                tOssLog.setType(tOssLog.getType() == null ?
                        null : LendRouteWayEnum.valueOf(tOssLog.getType()).getDesc());
            });
        } catch (Exception e) {
            log.error("枚举转换异常", e);
        }
        pagingResult.setRecordCount(pageInfo.getTotal());
        pagingResult.setPageCount(pageInfo.getPages());
        pagingResult.setPage(con.getPage());
        pagingResult.setPageSize(con.getPageSize());
        if (con.getPage() < pageInfo.getPages()) {
            pagingResult.setHasMore(true);
        }
        pagingResult.setRecords(ossLogBOS);
        return pagingResult;
    }

}
