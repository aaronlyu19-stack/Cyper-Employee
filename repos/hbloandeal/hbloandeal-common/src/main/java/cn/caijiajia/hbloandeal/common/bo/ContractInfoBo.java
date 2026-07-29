package cn.caijiajia.hbloandeal.common.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 协议信息
 *
 * @author hh～～
 * @date 2022/7/7 3:54 PM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ContractInfoBo {

    private String protocolTitle;

    private String protocolUrl;

    private String protocolPrefix;

    private String protocolUnCheckTip;

}
