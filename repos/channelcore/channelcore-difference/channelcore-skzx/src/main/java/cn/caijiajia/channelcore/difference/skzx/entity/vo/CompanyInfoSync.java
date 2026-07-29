package cn.caijiajia.channelcore.difference.skzx.entity.vo;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * <pre>
 * 公司信息同步对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/12/14
 */
@Setter
@Getter
public class CompanyInfoSync implements Serializable {

    private static final long serialVersionUID = 6623247406806436813L;

    /**
     * 公司名称
     */
    @NotBlank(message = "公司名称不能为空")
    private String companyName;
    /**
     * 详细地址
     */
    private String companyAddr;
}
