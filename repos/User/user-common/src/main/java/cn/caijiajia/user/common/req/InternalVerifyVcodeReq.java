/**
 * Caijiajia confidential
 * <p>
 * Copyright (C) 2017 Shanghai Shuhe Co., Ltd. All rights reserved.
 * <p>
 * No parts of this file may be reproduced or transmitted in any form or by any means,
 * electronic, mechanical, photocopying, recording, or otherwise, without prior written
 * permission of Shanghai Shuhe Co., Ltd.
 */
package cn.caijiajia.user.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * @author Elliott
 *
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class InternalVerifyVcodeReq {

    @NotBlank(message = "mobile cannot be blank.")
    private String mobile;
    @NotBlank(message = "seqNo cannot be blank.")
    private String seqNo;
    @NotBlank(message = "vcode cannot be blank.")
    private String vcode;

    private boolean toCreateUser;

}
