package cn.caijiajia.hbloandeal.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 二次签约bf 流程吐出结果bo
 *
 * @author hh～～
 * @date 2022/6/30 3:49 PM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ResignResultInfoBo {

    private String resignChannel;

    private String assetBank;

    private String assetId;

}
