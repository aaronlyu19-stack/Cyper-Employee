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
public class VerifyIdReq {

    @NotBlank(message = "certificateNo cannot be blank.")
    private String certificateNo;
    @NotBlank(message = "mobile cannot be blank.")
    private String mobile;
    @NotBlank(message = "realName cannot be blank.")
    private String realName;

}
