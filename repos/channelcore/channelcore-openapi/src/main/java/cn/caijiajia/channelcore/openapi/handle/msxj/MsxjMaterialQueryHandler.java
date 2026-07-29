package cn.caijiajia.channelcore.openapi.handle.msxj;

import cn.caijiajia.channelcore.service.common.gray.CustomerCenterGrayService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.openapi.entity.msxj.MsxjMaterialQueryRequest;
import cn.caijiajia.channelcore.openapi.entity.msxj.MsxjMaterialQueryResponse;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import com.google.common.collect.Lists;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * 资料状态查询
 *
 * @author wuxiaoxing
 * @date 2024/5/14 13:49
 */
@RestFulHandler(name = "msxjMaterialQuery", describe = "【接口】资料状态查询")
public class MsxjMaterialQueryHandler extends AbsRestFulHandlerService<MsxjMaterialQueryRequest, MsxjMaterialQueryResponse> {

    @Autowired
    private CustomerCenterGrayService customerCenterGrayService;
    @Autowired
    private UserApplyWrapMapper userApplyWrapMapper;

    /**
     * 校验
     *
     * @param msxjMaterialQueryRequest 请求
     * @throws BizException 异常
     */
    @Override
    public void verifyParameter(MsxjMaterialQueryRequest msxjMaterialQueryRequest) throws BizException {

    }

    /**
     * 处理_msxjMaterialQueryRequest，查询相关材料信息。
     *
     * @param msxjMaterialQueryRequest 查询请求，包含申请编号等信息。
     * @return 查询响应，包含是否需要更新材料等信息。
     * @throws ServiceException 如果查询过程中出现错误。
     */
    @Override
    public MsxjMaterialQueryResponse handle(MsxjMaterialQueryRequest msxjMaterialQueryRequest) throws ServiceException {
        // 根据申请编号查询用户申请信息
        UserApply userApply = userApplyWrapMapper.getUserApplyBySerial(msxjMaterialQueryRequest.getApplyNo(), SystemConstant.MSXJ_ROUTENAME);
        // 如果用户申请信息不存在，则抛出服务异常
        if (Objects.isNull(userApply)) {
            // 不存在授信
            throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_NOT_EXIST.getCode(), ChannelBusinessErrorEnum.CREDIT_NOT_EXIST.getMsg());
        }

        // 调用远程服务，查询用户申请信息
        List<UserApplyInfoResp> userApplyInfo = customerCenterGrayService.getUserApplyInfo(SystemConstant.MSXJ_ROUTENAME,userApply.getUid());
        // 获取查询结果的第一条信息
        UserApplyInfoResp userApplyInfoResp = userApplyInfo.get(0);

        // 获取身份证有效期结束日期
        String cardValidDateEnd = userApplyInfoResp.getCardValidDateEnd();

        // 初始化查询响应对象
        MsxjMaterialQueryResponse msxjMaterialQueryResponse = new MsxjMaterialQueryResponse();
        // 默认设置为需要更新材料
        msxjMaterialQueryResponse.setNeed(1);

        // 构建材料状态信息，此处表示OCR身份证过期
        List<MsxjMaterialQueryResponse.MaterialStatus> materialStatus = Lists.newArrayList(
                MsxjMaterialQueryResponse.MaterialStatus.builder()
                        .materialType("idCardOcr")
                        .reasonCode("002")
                        .reasonMsg("OCR超过有效期")
                        .build()
        );

        // 如果身份证有效期结束日期为空，则设置不需要更新材料，并返回
        if (StringUtils.isBlank(cardValidDateEnd)) {
            msxjMaterialQueryResponse.setNeed(0);
            msxjMaterialQueryResponse.setMaterialStatus(materialStatus);
            return msxjMaterialQueryResponse;
        }

        // 如果身份证有效期为长期，则直接返回，不需要更新材料
        if (cardValidDateEnd.contains(DateUtil.LONG_TERM_DESC)) {
            return msxjMaterialQueryResponse;
        }

        // 将身份证有效期结束日期转换为Date类型
        Date end = DateUtil.fromStr(cardValidDateEnd,DateUtil.THIRD_DATE_FORMAT);
        // 如果身份证有效期已经过去，则设置不需要更新材料，并返回
        if (end.before(new Date())) {
            msxjMaterialQueryResponse.setNeed(0);
            msxjMaterialQueryResponse.setMaterialStatus(materialStatus);
            return msxjMaterialQueryResponse;
        }

        // 如果所有条件检查通过，返回默认的查询响应对象
        return msxjMaterialQueryResponse;
    }

    /**
     * 请求转换
     *
     * @param request 请求
     * @return 装换后对象
     */
    @Override
    public Object convertToDo(Request request) {
        return null;
    }

    /**
     * 响应转换
     *
     * @param o 响应
     * @return 装换后对象
     */
    @Override
    public Response convertToDto(Object o) {
        return null;
    }
}