package cn.caijiajia.channelcore.openapi.handle.htjr;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.openapi.entity.htjr.HtjrSignContractRequest;
import cn.caijiajia.channelcore.openapi.entity.htjr.HtjrSignContractResponse;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.contract.common.req.ContractQuerySnapshotsReq;
import cn.caijiajia.contract.common.resp.ContractSnapshotResponse;
import cn.caijiajia.contract.feignclient.ContractFeignClient;
import com.google.common.collect.Lists;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Objects;

/**
 * 签章协议查询
 *
 * @author wuxiaoxing
 * @date 2024/5/14 13:49
 */
@RestFulHandler(name = "htjrSignContractQuery", describe = "【接口】签章协议查询")
public class HtjrSignContractQueryHandler extends AbsRestFulHandlerService<HtjrSignContractRequest, HtjrSignContractResponse> {

    @Autowired
    private ContractFeignClient contractFeignClient;
    @Autowired
    private ILendBasicService lendBasicService;
    @Autowired
    private ConfigsUtil configsUtil;

    private static final String SHOW_SIGN_URL_PREFIX = "/channelcore/sign/%s/content?bucketName=%s&filePath=%s";

    /**
     * 校验合同签约请求的合法性。
     * <p>
     * 本方法旨在对传入的合同签约请求进行详细的数据校验，确保请求中的所有信息都是完整且有效的。
     * 这样可以避免因数据不合法而导致的后续处理错误或异常，提高系统的稳定性和可靠性。
     *
     * @param htjrSignContractRequest 合同签约请求对象，包含了进行合同签约所需的所有信息。
     * @throws BizException 如果校验失败，即请求数据存在不合法或不完整的情况，将抛出业务异常。
     */
    @Override
    public void verifyParameter(HtjrSignContractRequest htjrSignContractRequest) throws BizException {

    }

    /**
     * 处理合同签署请求。
     * 根据请求中的合同ID，查询相应的借款订单和合同快照信息，构建并返回合同签署的响应信息。
     *
     * @param htjrSignContractRequest 合同签署请求对象，包含合同ID等信息。
     * @return HtjrSignContractResponse 合同签署响应对象，包含合同内容、名称和签署URL等信息。
     * @throws ServiceException 如果查询不到借款订单或合同快照信息，则抛出服务异常。
     */
    @Override
    public HtjrSignContractResponse handle(HtjrSignContractRequest htjrSignContractRequest) throws ServiceException {
        // 从合同ID中提取模板代码和订单号
        String templateCode = StringUtils.substringBeforeLast(htjrSignContractRequest.getContractId(), "_");
        String orderNo = StringUtils.substringAfterLast(htjrSignContractRequest.getContractId(), "_");

        // 根据订单号查询借款订单信息
        LendOrder lendOrder = lendBasicService.queryByOrderNo(orderNo);
        // 如果借款订单不存在，则抛出服务异常
        if (Objects.isNull(lendOrder)) {
            // 借款订单不存在
            throw new ServiceException(ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getCode(), ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getMsg());
        }

        // 构建查询合同快照的请求对象
        ContractQuerySnapshotsReq contractQuerySnapshotsReq = new ContractQuerySnapshotsReq();
        contractQuerySnapshotsReq.setUid(lendOrder.getUid());
        contractQuerySnapshotsReq.setBizSerial(lendOrder.getOrderNo());
        contractQuerySnapshotsReq.setTemplateCodes(Lists.newArrayList(templateCode));

        // 调用合同Feign客户端，查询合同快照信息
        List<ContractSnapshotResponse> contractSnapshotResponses = contractFeignClient.querySnapshotsInfoByRule(contractQuerySnapshotsReq);
        // 如果合同快照信息为空，则抛出服务异常
        if (CollectionUtils.isEmpty(contractSnapshotResponses)) {
            // 签章协议不存在
            throw new ServiceException(ChannelBusinessErrorEnum.SIGN_CONTRACT_NOT_EXIST.getCode(), ChannelBusinessErrorEnum.SIGN_CONTRACT_NOT_EXIST.getMsg());
        }

        // 根据借款订单的渠道代码，查询渠道配置信息
        ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(lendOrder.getChannel());
        // 获取合同签署URL的前缀
        String signUrlPrefix = channelConfig.getContractConfig().getSignUrlPrefix();

        // 构建合同签署响应对象
        ContractSnapshotResponse contractSnapshotResponse = contractSnapshotResponses.get(0);
        HtjrSignContractResponse htjrSignContractResponse = new HtjrSignContractResponse();
        // 设置合同内容为签署URL和合同文件路径的拼接结果
        htjrSignContractResponse.setContractContent(signUrlPrefix + this.buildUrl(lendOrder.getChannel(), contractSnapshotResponse.getBucketName(), contractSnapshotResponse.getFilePath()));
        htjrSignContractResponse.setContractName(contractSnapshotResponse.getName());
        htjrSignContractResponse.setTextType("URL");

        return htjrSignContractResponse;
    }

    private String buildUrl(String channel, String bucketName, String filePath) {
        return String.format(SHOW_SIGN_URL_PREFIX, channel, bucketName, filePath);
    }

    /**
     * 请求转换
     * @param request 请求
     * @return 装换后对象
     */
    @Override
    public Object convertToDo(Request request) {
        return null;
    }

    /**
     * 响应转换
     * @param o 响应
     * @return 装换后对象
     */
    @Override
    public Response convertToDto(Object o) {
        return null;
    }
}
