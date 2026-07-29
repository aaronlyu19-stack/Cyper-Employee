/**
 * Caijiajia confidential
 * <p>
 * Copyright (C) 2018 Shanghai Shuhe Co., Ltd. All rights reserved.
 * <p>
 * No parts of this file may be reproduced or transmitted in any form or by any means,
 * electronic, mechanical, photocopying, recording, or otherwise, without prior written
 * permission of Shanghai Shuhe Co., Ltd.
 */
package cn.caijiajia.user.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 *
 * Author: hezhihua
 * Date: 2018/3/22
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class GetAppChannelResp {

    private String tdid;
    private String appName;
    private String spreadUrl;
    private String spreadName;
    private String channelPackageId;
}

