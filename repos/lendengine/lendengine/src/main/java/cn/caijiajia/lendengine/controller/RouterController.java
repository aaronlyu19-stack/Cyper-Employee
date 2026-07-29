package cn.caijiajia.lendengine.controller;

import cn.caijiajia.lendengine.common.req.OssLogReq;
import cn.caijiajia.lendengine.common.resp.OssLogResp;
import cn.caijiajia.lendengine.service.impl.s3Service.OssLogPagingCon;
import cn.caijiajia.lendengine.service.lend.v3.bizflow.util.LendRouteV3Constants;
import cn.caijiajia.lendengine.service.s3service.OssLogService;
import cn.caijiajia.lendengine.service.s3service.S3JsonStoreService;
import com.alibaba.fastjson.JSON;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.Map;


/**
 * 路由控制
 *
 * @Auther: guoxijin
 * @Date: 2018/7/24 16:16
 * @Description:
 */

@EnableAsync
@RestController
@RequestMapping("/router")
public class RouterController {

    @Autowired
    private OssLogService ossLogService;

    @Autowired
    private S3JsonStoreService s3JsonStoreService;

    @Autowired
    private ModelMapper modelMapper;

    /**
     * 获取oss上传记录（分页）
     *
     * @param ossLogReq
     * @return
     */
    @RequestMapping(value = "/getOssLogPageInfo", method = RequestMethod.GET)
    public OssLogResp getOssLogPageInfo(@Valid OssLogReq ossLogReq) {
        if (ossLogReq.getEndDate().before(ossLogReq.getStartDate())) {
            throw new IllegalArgumentException("endDate不能小于startDate");
        }
        OssLogPagingCon con = modelMapper.map(ossLogReq, OssLogPagingCon.class);
        con.setOrderBy("created_at");
        return OssLogResp.builder().
                pagingResult(ossLogService.getOssLogPageInfo(con))
                .build();
    }

    /**
     * 根据file_key到oss获取数据
     *
     * @param
     * @return
     */
    @RequestMapping(value = "/getOssLogDetail/{fileKey}", method = RequestMethod.GET)
    public String getOssLogDetail(@PathVariable("fileKey") String fileKey) {
        return JSON.toJSONString(s3JsonStoreService.getObject(LendRouteV3Constants.TABLE_ROUTE_V3_LOG_NAME,
                fileKey, Map.class));
    }

}
