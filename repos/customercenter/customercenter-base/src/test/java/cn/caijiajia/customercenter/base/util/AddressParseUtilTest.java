package cn.caijiajia.customercenter.base.util;

import org.junit.Test;

public class AddressParseUtilTest {

    @Test
    public void resolveAddress() {

        String address = "新疆维吾尔自治区乌鲁木齐市新市区";
        AddressParseUtil.AddressComponent addressComponent = AddressParseUtil.resolveAddress(address);
        assert (addressComponent.getCounty().equals("新市区"));

        address = "新疆维吾尔自治区乌鲁木齐市新市";
        addressComponent = AddressParseUtil.resolveAddress(address);
        assert (addressComponent.getCounty().equals("新市"));
        address = "湖南省常德市津市市";
        addressComponent = AddressParseUtil.resolveAddress(address);
        assert (addressComponent.getCounty().equals("津市市"));
        address = "河南省新乡市辉县市";
        addressComponent = AddressParseUtil.resolveAddress(address);
        assert (addressComponent.getCounty().equals("辉县市"));
        address = "上海上海市浦东新区";
        addressComponent = AddressParseUtil.resolveAddress(address);
        assert (addressComponent.getCity().equals("上海市"));
        address = "上海市上海市浦东新区";
        addressComponent = AddressParseUtil.resolveAddress(address);
        assert (addressComponent.getProvince().equals("上海市"));
        address = "北京北京市浦东新区";
        addressComponent = AddressParseUtil.resolveAddress(address);
        assert (addressComponent.getProvince().equals("北京"));
    }
}