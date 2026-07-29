package cn.caijiajia.fundcore.feign.obtiandata.resp.company;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CompanyInfoBo {

    //企业名称
    private String entName;

    //社会统一信用代码
    private String creditCode;

    //ocr识别的企业名称
    private String entNameOcr;

    //ocr识别的社会统一信用代码
    private String creditCodeOcr;

    //行业门类代码
    private String industryPhyCode;

    //国民经济行业代码
    private String industryCode;

    //法人姓名
    private String frName;

    //企业名称
    private String reqEntName;

    //企业名称
    private String reqCreditCode;

}

