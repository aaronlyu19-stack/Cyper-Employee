package cn.caijiajia.channelcore.difference.defaults.controller;


import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.entity.webvo.defaults.contract.ContractListReq;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.service.bo.contract.ApiWebUserInfoResp;
import cn.caijiajia.channelcore.service.bo.contract.ContractVo;
import cn.caijiajia.channelcore.service.bo.contract.StaticContractContentBO;
import cn.caijiajia.channelcore.service.common.contract.IContractService;
import cn.caijiajia.channelcore.service.common.contract.ISignService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.consts.ContractTypeEnum;
import cn.caijiajia.channelcore.utils.StringUtil;
import cn.caijiajia.contract.common.resp.ContractTemplateResp;
import cn.hutool.core.bean.BeanUtil;
import lombok.extern.slf4j.Slf4j;

/**
 * Created by xun.wang on 2021/04/12.
 */
@Controller
@RequestMapping("/")
@Slf4j
public class ContractController {
    @Autowired
    private IContractService contractService;
    @Autowired
    private ISignService signService;
    @Resource
    private IUserService userService;
    
    private static final String ERROR_PARAMS = "itsgonnafail";

    /**
     * 协议列表页面
     *
     * @param channel
     * @param contractListReq
     * @param request
     * @param response
     * @return
     * @throws Exception
     */
    @GetMapping(value = "/contract/{channel}/page")
    public String getContractListPage(@PathVariable("channel") String channel, @Valid ContractListReq contractListReq, HttpServletRequest request, HttpServletResponse response) throws Exception {
        ContractTypeEnum type = ContractTypeEnum.getContractType(contractListReq.getContractPage());
        //查询协议列表
        List<ContractVo> contracts = contractService.getContractListV2(channel, contractListReq);
        if (CollectionUtils.isEmpty(contracts)) {
            throw new ServiceException(ChannelBusinessErrorEnum.CONTRACTLIST_IS_NULL_CODE.getCode(), ChannelBusinessErrorEnum.CONTRACTLIST_IS_NULL_CODE.getMsg());
        }
        this.noCache(response);
        request.setAttribute("contractList", contracts);
        request.setAttribute("pageTitle", type.getDesc());
        return "ftl/contractList";
    }


    /**
     * 通过渠道和参数获取合同内容的V3版本接口。
     *
     * @param channel  渠道标识，用于定位具体的合同内容来源。
     * @param params   参数字符串，包含合同列表请求的详细信息，需要解码后解析。
     * @param request  HTTP请求对象，可用于获取请求中的其他信息。
     * @param response HTTP响应对象，可用于设置响应信息。
     * @return 返回合同内容的字符串表示，实际内容由getContractV2Content处理生成。
     */
    @GetMapping(value = "/contract/{channel}/v3/content/{params}")
    public String getContractV3Content(@PathVariable("channel") String channel, @PathVariable("params") String params,
                                       HttpServletRequest request, HttpServletResponse response) {
        if (StringUtils.isBlank(params) || ERROR_PARAMS.equals(params)) {
            request.setAttribute("pageTitle","");
            request.setAttribute("contractText","");
            request.setAttribute("userId","");
            return "ftl/contract";
        }
        // 尝试将参数字符串解码并解析为ContractListReq对象
        ContractListReq contractListReq = null;
        try {
            contractListReq = JSON.parseObject(URLDecoder.decode(params, "UTF-8"), ContractListReq.class);
        } catch (UnsupportedEncodingException e) {
            log.error("合同预览v3接口解码失败，{}", e.getMessage());
            e.printStackTrace();
        }
        // 调用V2版本的接口来处理合同内容的获取，这里假设V3和V2的内容获取逻辑主要区别在于参数的解析方式。
        return getContractV2Content(channel, contractListReq, request, response);
    }

    /**
     * 协议内容 v2
     *
     * @param channel
     * @param contractListReq
     * @param request
     * @param response
     * @return
     */
    @GetMapping(value = "/contract/{channel}/v2/content")
    public String getContractV2Content(@PathVariable("channel") String channel, ContractListReq contractListReq,
                                       HttpServletRequest request, HttpServletResponse response) {
        ContractTemplateResp contractTemplateResp = contractService.getStaticContractContentV2(channel, contractListReq);
        this.noCache(response);
        request.setAttribute("pageTitle", contractTemplateResp.getName());
        request.setAttribute("contractText", contractTemplateResp.getContent());
        request.setAttribute("userId", contractListReq.getUserId());
        if (StringUtils.isNotBlank(contractListReq.getUserId())) {
            UserInfo userInfo = userService.queryByCuidAndChannel(contractListReq.getUserId(), channel);
            if (Objects.nonNull(userInfo) && StringUtils.isNotBlank(userInfo.getMobile())) {
                request.setAttribute("mobile", StringUtil.desensitizationMobile(userInfo.getMobile()));
            }
        }
        return "ftl/contract";
    }
    
    @GetMapping(value = "/contract/{channel}/v4/content")
    public String getContractV4Content(
    		                           @PathVariable("channel") String channel, 
    		                           @RequestParam("p_t") String token,
                                       HttpServletRequest request, HttpServletResponse response) {
    	this.noCache(response);
    	StaticContractContentBO contractTemplateResp = contractService.getStaticContractContentV4(channel, token);
    	Map<String, Object> attribustes = BeanUtil.beanToMap(contractTemplateResp, false, false);
    	if (Objects.nonNull(attribustes)) {
    		attribustes.entrySet().stream().filter(entryIgnore -> !Arrays.asList("ftlPage").contains(entryIgnore.getKey())).forEach(entry -> 
    		request.setAttribute(entry.getKey(),entry.getValue()));
    	}
        return contractTemplateResp.getFtlPage();
    }

    @GetMapping(value = "/contract/{channel}/list")
    public String getContractList(@PathVariable("channel") String channel, @Valid ContractListReq contractListReq, HttpServletRequest request, HttpServletResponse response) throws Exception {
        ContractTypeEnum type = ContractTypeEnum.getContractType(contractListReq.getContractPage());
        //查询协议列表
        List<ContractVo> contracts = contractService.getContractList(channel, contractListReq);
        if (CollectionUtils.isEmpty(contracts)) {
            throw new ServiceException(ChannelBusinessErrorEnum.CONTRACTLIST_IS_NULL_CODE.getCode(), ChannelBusinessErrorEnum.CONTRACTLIST_IS_NULL_CODE.getMsg());
        }
//        ContractVo v1=new ContractVo(1,"个人信息查询及使用授权书","/channelcore/default/contract/HELLO/content/132?userId=FaDMDXpdHClQkHq82ekeozpnoDn6Q&orderNo=null&r_c=HELLO");
//        ContractVo v2=new ContractVo(2,"用户个人信息保护政策","/channelcore/default/contract/HELLO/content/132?userId=FaDMDXpdHClQkHq82ekeozpnoDn6Q&orderNo=null&r_c=HELLO");
//        ContractVo v3=new ContractVo(3,"还呗用户注册服务协议","/channelcore/default/contract/HELLO/content/132?userId=FaDMDXpdHClQkHq82ekeozpnoDn6Q&orderNo=null&r_c=HELLO");
//        List<ContractVo> contracts= Lists.newArrayList(v1,v2,v3);

        this.noCache(response);
        request.setAttribute("contractList", contracts);
        request.setAttribute("pageTitle", type.getDesc());
        return "ftl/contractList";
    }

    @GetMapping(value = "/contract/{channel}/content/{id}")
    public String getContract(@PathVariable("channel") String channel, @PathVariable("id") String id, @RequestParam(required = false) String userId, String orderNo, HttpServletRequest request, HttpServletResponse response) {
        ContractTemplateResp contractContent = contractService.getStaticContractContent(channel, id);

        Map<String, String> contractItem = Maps.newHashMap();
        if (StringUtils.isNotBlank(userId)) {
            ApiWebUserInfoResp userInfoResp = contractService.getContractUserInfo(channel, userId, orderNo);
            String mobile = userInfoResp.getMobile();
            if (StringUtils.isNotEmpty(mobile)) {
                request.setAttribute("mobile", StringUtil.desensitizationMobile(mobile));
            }
            contractItem = contractService.convertContractUserInfo(userInfoResp);
        }
        this.noCache(response);

        request.setAttribute("pageTitle", contractContent.getName());
        request.setAttribute("contractText", contractService.convertTemplate(contractContent.getContent(), contractItem));
        request.setAttribute("userId", userId);

//        request.setAttribute("pageTitle", "个人信息查询及使用授权书");
//        request.setAttribute("contractText", "尊敬的客户：为了维护您的权益，请在签署本授权书前，仔细阅读本授权书各条款（特别是黑体字条款），关注您在授权书中的权利、义务。\n" +
//                "\n" +
//                "中银消费金融有限公司：\n" +
//                "本人向贵司作以下不可撤销的授权：\n" +
//                "1、授权贵司在本人信贷业务申请阶段及业务存续直至结清销户期间，向中国人民银行金融信用基础数据库查询、收集、打印本人的征信信息。\n" +
//                "\n" +
//                "2、本人同时授权贵司可在本人信贷业务申请阶段及业务存续直至结清销户期间，向有关机构或单位（包括但不限于合法设立的征信机构或第三方数据库、公安、公积金、社保、税务、民政、物流、通信运营商、电子商务平台、中国互联网金融协会、互联网平台等第三方机构）查询、收集、打印本人的征信信息、财产信息、联络方式、关系人、资信状况、就业情况、收入情况、婚姻情况、学历信息、地址信息、位置数据、通讯行为、通讯信息、互联网使用信息、互联网使用行为等信息并保留相关核查资料等，并保证不会因上述机构或单位配合贵司提供有关信息或确认事项而向上述机构或单位以任何形式提出权利主张。\n" +
//                "\n" +
//                "3、授权贵司在本人信贷业务申请阶段及业务存续直至结清销户期间，向芝麻信用管理有限公司（以下简称“芝麻信用”）以及腾讯征信有限公司（以下简称“腾讯征信”）查询本人的芝麻分、腾讯分及相关信用信息；授权贵司将包括但不限于姓名、身份证号码和手机号码传递给芝麻信用以及腾讯征信，用于芝麻信用以及腾讯征信自行或通过合作机构对本人的身份信息进行验证；当本人发生违约或其他影响信用的行为时，本人授权芝麻信用以及腾讯征信可根据贵司的查询请求，提供可以联系到本人的电话号码、地址等联系信息，用于追究违约责任；本人了解芝麻信用以及腾讯征信会记录本人的违约行为并依法向他人提供，这可能影响本人的贷款等信用生活服务。本人在此声明并同意，为了使用芝麻信用以及腾讯征信提供的服务，本人同意向芝麻信用以及腾讯征信做出上述相关授权。\n" +
//                "\n" +
//                "4、上述所有查询、收集信息可用于以下用途：\n" +
//                "（1）审核本人的授信及贷款申请。\n" +
//                "（2）授信额度授予后对额度的管理。\n" +
//                "（3）处理贷后管理事务（包括但不限于合理评估本人经营状况，防控风险等）。\n" +
//                "（4）征信异议核查。\n" +
//                "（5）为保护本人的账户安全，也为了提供更好、更优和更加个性化的服务，将采集的个人信息用于核实比较信息的准确性，并与第三方数据测试/验证信息的真实性。\n" +
//                "（6）用于预防、阻止、发现、调查欺诈、危害安全、违法或者违反贵司协议、政策或规则的行为，用于开展反洗钱相关调查，以保护本人、贵司或其他第三方的合法权益。\n" +
//                "（7）本人或本人的关联方的纠纷未能协商解决而需要通过借助催收及法律途径解决的，将本人的信息提供给催收公司、律师事务所、法院、仲裁委员会和其他有权机关。\n" +
//                "（8）将采集的信息用于公司内部（或）与合作机构开展大数据整理、研究、分析、加工、实验、运用，进行测试分析，建模研究、效果分析等目的予以使用。\n" +
//                "（9）为了提供更好、更优和更加个性化的服务，将与来自其他产品/服务所获得的信息结合起来，向本人推荐产品及服务、开展市场调查。\n" +
//                "（10）经本人许可的其他用途。\n" +
//                "\n" +
//                "5、本人同意并授权贵司在本人信贷业务申请阶段及业务存续直至结清销户期间，向中国人民银行金融信用信息基础数据库、合法设立的包含芝麻信用管理有限公司，腾讯征信有限公司等机构在内的八家试点征信机构和第三方数据库、中国互联网金融协会等机构报送本人信用信息，报送的信用信息包括但不限于信贷信息及对本人信用状况构成负面影响的信息，同时允许上述机构在不违反法律法规的前提下可对外披露本人的信用信息。本人同意贵司在本条授权范围内实际报送本人信用信息是无需另行逐条通知本人。\n" +
//                "\n" +
//                "6、本人同意并授权合法成立的包含芝麻信用管理有限公司，腾讯征信有限公司在内的八家试点征信机构，以及与贵司有合作关系的第三方数据库、信息查询服务机构及信息验证服务机构可在本人信贷业务申请阶段及业务存续直至结清销户期间向本人或其他合法成立的有关机构或单位采集本人的个人信息、收入信息、社保信息、财产信息（例如存款、有价证券、商业保险等信息）、和不动产信息，并可依法整理、保存、加工、使用、研究，并对外提供可能含有个人信用评分/资信评级的个人信用/资信报告，同时授权贵司向上述机构查核本人的上述信息。本人已被明确告知查询、采集上述信息可能会给本人带来不利后果（例如采集这些信息对本人的信用评级/评分，资信报告等结果可能产生的不利影响），但本人仍然同意合法成立且与贵司有合作关系的征信机构、数据服务机构、信息查询服务机构及信息验证服务机构采集并向贵司提供这些信息。\n" +
//                "\n" +
//                "7、在本人信贷业务申请阶段及业务存续直至结清销户期间，本人同意并授权贵司在下列情形下与第三方分享本人必要的信息，除法律法规另有规定外，该第三方使用本人个人信息时应遵守法律法规以及该第三方与贵司之间的保密义务：\n" +
//                "（1）为提升本人产品和服务体验，或为防范风险，或为本人推荐更好、更优质或更适合的产品和服务，贵司需由第三方机构代为履行部分职能，包括但不限于发送信函、电子邮件或短信、提供市场营销帮助、提供搜索结果和链接、数据服务（包括但不限于数据查询、分析、验证及测试等）、支付服务、贷款催收、诉讼处理、其他外包服务以及贵司认为必要的其他第三方服务等，本人授权贵司向上述主体提供为履行其职责所需的本人个人信息。同时授权贵司将上述代为履行行为产生的结果用于为本人提供的服务中。\n" +
//                "（2）本人知悉某些服务、产品或推广活动由贵司伙伴提供或由贵司与第三方共同提供，贵司与上述第三方共享必要信息。例如：当本人通过贵司合作伙伴的网络平台接受贵司提供的产品/服务，本人授权，为了便利的向本人提供金融服务及其他增值服务（包括但不限于贷款信息查询、展示及还款等）之必要，贵司可将本人必要的个人信息、金融信息提供给贵司的合作伙伴。当贵司与合作伙伴联合为本人提供金融服务，本人授权，贵司与合作伙伴可以共享各自所收集的本人个人信息，以便更好的为本人提供服务。\n" +
//                "（3）根据法律法规或者行政机关、司法机关、有关监管及行业协会要求以及基于诉讼/仲裁需要，将本人信息披露或者报送给行政机关、司法机关、监管部门、行业自律组织和监管信息系统。如果贵司确定本人出现违反适用的法律法规、贵司及其关联公司规则或相关协议的情况，或为保护贵司及其关联公司或其他用户或公众的权利、财产或安全免遭损害，贵司也有权披露关于本人的相关违法/违规行为以及贵司已对本人采取的措施。\n" +
//                "（4）协助解决争议。某些情况下只有共享本人的信息，才能处理本人与他人的纠纷或争议。\n" +
//                "（5）为实现第4条中使用用途而向第三方提供。\n" +
//                "（6）获得本人同意或授权的其他情形。\n" +
//                "\n" +
//                "本授权书的授权期限：自本人点击（勾选）“同意”选项之日起至本人在贵司的所有信贷业务结清之日止。\n" +
//                "\n" +
//                "授权人声明：贵司已依法向本人提示了相关条款（特别是黑体字条款），应本人要求对相关条款的概念、内容及法律效果做了说明，本人已经知悉并理解上述条款，本人通过“还呗互联网贷款”平台点击（勾选）“同意”选项即视为本人对本授权书的签署和确认。\n" +
//                "\n" +
//                "若本人与贵司发生任何争议，本人同意首先应友好协商解决。若协商不成的，本人同意将争议提交至被授权人(中银消费金融有限公司)所在地有管辖权的人民法院管辖。本授权书适用中华人民共和国大陆地区法律。\n" +
//                "\n" +
//                "备注：中银消费金融有限公司承诺查询、报送均不超出授权范围，对相关信息承担保密义务，超出授权范围查询的一切后果及法律责任由中银消费金融有限公司承担。");
        return "ftl/contract";
    }


    private void noCache(HttpServletResponse response) {
        response.setHeader("Cache-control", "no-cache, max-age=0, must-revalidate, no-store");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);
        response.setContentType("text/html;charset=utf-8");
    }

    /**
     * 贷后协议展示页面
     *
     * @param channel
     * @param orderNo
     * @param request
     * @param response
     * @return
     * @throws Exception
     */
    @GetMapping(value = "/sign/{channel}/list")
    public String getSignList(@PathVariable("channel") String channel, @RequestParam("orderNo") String orderNo, HttpServletRequest request, HttpServletResponse response) throws Exception {
        //查询协议列表
        List<ContractVo> contracts = contractService.convertSignList(channel, orderNo);
        if (CollectionUtils.isEmpty(contracts)) {
            throw new ServiceException(ChannelBusinessErrorEnum.CONTRACTLIST_IS_NULL_CODE.getCode(), ChannelBusinessErrorEnum.CONTRACTLIST_IS_NULL_CODE.getMsg());
        }

        this.noCache(response);
        request.setAttribute("contractList", contracts);
        request.setAttribute("pageTitle", "贷后相关协议");
        return "ftl/contractList";
    }


    /**
     * 在线pdf预览签章协议
     */
    @GetMapping(value = "/sign/{channel}/content")
    public void getSignForPdf(HttpServletResponse response,
                              @PathVariable("channel") String channel,
                              @RequestParam("bucketName") String bucketName,
                              @RequestParam("filePath") String filePath) {
        log.info("在线pdf预览 doing...channel={},bucketName={},filePath={}", channel, bucketName, filePath);
        signService.getSignForPdf(response, bucketName, filePath);
    }

    /**
     * 在线pdf预览签章协议
     * 增加验签
     */
    @GetMapping(value = "/sign/{channel}/content/v2")
    public void getSignForPdf(HttpServletResponse response,
                              @PathVariable("channel") String channel,
                              @RequestParam("p_t") String token) {
        signService.getSignForPdfWithAuth(response, channel, token);
    }


}
