/*
  Caijiajia confidential
  <p>
  Copyright (C) 2015 Shanghai Shuhe Co., Ltd. All rights reserved.
  <p>
  No parts of this file may be reproduced or transmitted in any form or by any means,
  electronic, mechanical, photocopying, recording, or otherwise, without prior written
  permission of Shanghai Shuhe Co., Ltd.
 */
package cn.caijiajia.payment.common.bo;

import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * 协议号信息
 */
@Setter
@Getter
@ApiModel("协议号信息")
public class UserPaySignContractInfoBo {

    /**
     * 支付渠道
     */
    @ApiModelProperty(value = "支付渠道")
    private ThirdPartyChannel thirdPartyChannel;

    /**
     * 较大规模金额「单位分」两种金额必传其一
     */
    @ApiModelProperty(value = "协议号")
    private String contractNo;

}
