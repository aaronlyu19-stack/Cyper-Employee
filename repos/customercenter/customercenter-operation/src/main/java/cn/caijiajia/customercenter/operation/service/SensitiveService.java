package cn.caijiajia.customercenter.operation.service;

import cn.caijiajia.customercenter.operation.convert.SensitiveConvert;
import cn.caijiajia.customercenter.operation.po.SensitiveAccessLog;
import cn.caijiajia.customercenter.operation.repository.SensitiveAccessLogRepository;
import cn.caijiajia.customeroperation.common.req.SensitiveAccessQueryReq;
import cn.caijiajia.customeroperation.common.resp.base.CustomerPageInfo;
import cn.caijiajia.customeroperation.common.vo.SensitiveAccessLogVo;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * 功能描述：敏感信息相关服务
 *
 * @author 刘豪
 * @date 2024/5/2 16:21
 */
@Service
@Slf4j
public class SensitiveService {

    @Resource
    private SensitiveAccessLogRepository sensitiveAccessLogRepository;

    @Resource
    private SensitiveConvert sensitiveConvert;

    /**
     * 查询敏感访问日志
     *
     * @param queryReq 查询请求对象，包含查询条件、分页信息等
     * @return 返回封装了查询结果的CustomerPageInfo对象，其中包含分页信息和转换后的敏感访问日志Vo列表
     */
    public CustomerPageInfo<SensitiveAccessLogVo> querySensitiveAccessLogs(SensitiveAccessQueryReq queryReq) {

        // 分页查询
        PageHelper.startPage(queryReq.getCurrentPage(), queryReq.getPageSize());
        List<SensitiveAccessLog> sensitiveAccessLogs = sensitiveAccessLogRepository.querySensitiveAccessLogs(queryReq);

        // 分页信息处理
        PageInfo<SensitiveAccessLog> sensitiveAccessLogVoPageInfo = new PageInfo<>(sensitiveAccessLogs);

        // 将查询结果转换为需要的视图对象
        CustomerPageInfo<SensitiveAccessLogVo> sensitiveAccessLogVoCustomerPageInfo = new CustomerPageInfo<>();
        sensitiveAccessLogVoCustomerPageInfo.setTotal(sensitiveAccessLogVoPageInfo.getTotal());
        sensitiveAccessLogVoCustomerPageInfo.setDataList(sensitiveConvert.convertSensitiveAccessLogVoList(sensitiveAccessLogs));
        return sensitiveAccessLogVoCustomerPageInfo;
    }


}
