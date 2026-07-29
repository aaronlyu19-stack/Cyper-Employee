package cn.caijiajia.channelcore.integration.http.feign.creditcore;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * <pre>
 * 身份证ocr资信数据
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/12/16
 */
@Getter
@Setter
public class IdCardOcrResp implements Serializable {
    private static final long serialVersionUID = 1336796007615749932L;

    /**
     * 生日
     */
    private String birthday;
    /**
     * 地址
     */
    private String address;
    /**
     * 性别
     */
    private String gender;
    /**
     * 民族
     */
    private String nation;
    /**
     * 身份证号
     */
    private String cardId;
    /**
     * 姓名
     */
    private String name;
    /**
     * 签发机关
     */
    private String agency;
    /**
     * 身份证有效期
     */
    private String validDate;
}
