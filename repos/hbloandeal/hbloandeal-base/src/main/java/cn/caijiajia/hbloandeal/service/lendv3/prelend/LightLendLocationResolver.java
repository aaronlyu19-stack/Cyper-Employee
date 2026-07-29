package cn.caijiajia.hbloandeal.service.lendv3.prelend;

import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.contants.LendSubmitNextStep;
import cn.caijiajia.hbloandeal.lend.v2.prelend.PreLendV2Req;
import cn.caijiajia.hbloandeal.lend.v2.prelend.PreLendV2Resp;
import cn.caijiajia.hbloandeal.service.helper.LendLocationHelper;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendResolver;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;


/**
 * @author gyk
 * @describle: 轻资产支持H5-居住地
 */
@Slf4j
@Service
public class LightLendLocationResolver implements LendResolver<PreLendV2Req, PreLendV2Resp>  {


  @Autowired
  private Configs configs;

  @Autowired
  private LendV2CacheService lendV2CacheService;

  @Autowired
  private ModelMapper modelMapper;

  @Autowired
  private LendLocationHelper lendLocationHelper;


  @Override
  public PreLendV2Resp resolveLendProcess(PreLendV2Req preLendV2Req) {
    //h5灰度外直接返回
    if (configs.getLightH5GraySwitch() == 0){
      return null;
    }
    String assetBank = lendV2CacheService.getAssetBank(preLendV2Req.getLoanLifeToken());
    List<String> h5LendLocationBankList = configs.getLightH5LendLocationBankList();
    if (StringUtil.isNullOrEmpty(assetBank)){
      return null;
    }
    if (CollectionUtils.isEmpty(h5LendLocationBankList)){
      return null;
    }
    if (!h5LendLocationBankList.contains(assetBank)){
      return null;
    }

    //用户提交了居住地，加入缓存，返回null，直接进行下一个process
    if (StringUtil.isNotEmpty(preLendV2Req.getLightLendLocation())){
      lendV2CacheService.cacheLightLocationH5(preLendV2Req.getLoanLifeToken(),assetBank,preLendV2Req.getLightLendLocation());
      return null;
    }

    //缓存有值，则不需要弹框
    if (StringUtil.isNotEmpty(lendV2CacheService.queryLightLocationH5(preLendV2Req.getLoanLifeToken(),assetBank))){
      return null;
    }

    //弹框提示
    if (StringUtil.isNullOrEmpty(preLendV2Req.getLightLendLocation())){
      PreLendV2Resp.LightH5LendLocationAlert lightH5LendLocationAlert =
              modelMapper.map(configs.getLightH5LendLocationConfig(),PreLendV2Resp.LightH5LendLocationAlert.class);
      lightH5LendLocationAlert.setInputValue(StringUtil.isNotEmptyToString(lendLocationHelper.queryUserLocationAddress(preLendV2Req.getUid())));
      return PreLendV2Resp.builder()
              .lightH5LendLocationAlert(lightH5LendLocationAlert)
              .lendSubmitNextStep(LendSubmitNextStep.NEXT_STEP_LIGHT_H5_LEND_LOCATION)
              .build();
    }
    return null;
  }

}
