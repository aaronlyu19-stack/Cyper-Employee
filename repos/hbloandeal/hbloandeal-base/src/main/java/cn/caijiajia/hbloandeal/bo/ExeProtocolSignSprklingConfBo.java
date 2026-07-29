package cn.caijiajia.hbloandeal.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author hh～～
 * @BelongsPackage: cn.caijiajia.hbloandeal.bo
 * @BelongsProject: hbloandeal
 * @Description：协议签约策略执行配置bo
 * @date 2/2/23 10:56 AM
 * @Version 1.0
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ExeProtocolSignSprklingConfBo {


    /**
     * 执行超时时间
     */
    private Integer timeOut;

    /**
     * 执行策略场景
     */
    private List<String> scenes;

}
