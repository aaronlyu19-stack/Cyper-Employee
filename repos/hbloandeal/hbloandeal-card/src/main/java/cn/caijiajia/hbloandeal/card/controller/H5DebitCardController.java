package cn.caijiajia.hbloandeal.card.controller;

import cn.caijiajia.hbloandeal.card.service.H5DebitCardService;
import cn.caijiajia.hbloandeal.card.vo.H5DebitCardQueryPageVo;
import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.repository.query.Param;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * h5 储蓄卡绑卡相关
 *
 * @author hh～～
 * @date 2022/3/16 12:27 PM
 */
@RestController
@Api(description = "h5-卡-储蓄卡相关接口")
@RequestMapping("/card/debit")
public class H5DebitCardController {

    @Autowired
    private H5DebitCardService h5DebitCardService;

    /**
     * 获取绑定储蓄卡页信息
     *
     * @param assetBank
     * @return
     */
    @GetMapping("/h5/support/bindInfo")
    public H5DebitCardQueryPageVo h5DebitCardQueryPageInfo(@Param("assetBank") String assetBank) {

        return h5DebitCardService.h5DebitCardQueryPageInfo(assetBank);
    }

}
