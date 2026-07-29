package cn.caijiajia.channelcore.utils;

import cn.caijiajia.channelcore.entity.webvo.defaults.credit.LBSInfoReq;
import org.apache.commons.lang3.StringUtils;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AddressUtil {

    /**
     * 解析地址
     * @param address
     * @return
     */
    public static Map<String,String> getAddressInfo(String address) {
        //1级 省 自治区  2级 市 自治州 地区 3级：区县市旗(镇？)
        String province = null, city = null, provinceAndCity = null, town = null;
        Map<String, String> row = new LinkedHashMap<>();
        List<Map<String, String>> table = new ArrayList<>();
        Map<String, String> resultMap = new HashMap<>(4);

        if (address.startsWith("香港特别行政区")) {
            resultMap.put("province", "香港");
            return resultMap;
        } else if (address.contains("澳门特别行政区")) {
            resultMap.put("province", "澳门");
            return resultMap;
        } else if (address.contains("台湾")) {
            resultMap.put("province", "台湾");
            return resultMap;
        } else {
            //普通地址
            String regex = "((?<provinceAndCity>[^市]+市|.*?自治州|.*?区|.*县)(?<town>[^区]+区|.*?市|.*?县|.*?路|.*?街|.*?道|.*?镇|.*?旗)(?<detailAddress>.*))";
            Matcher m = Pattern.compile(regex).matcher(address);
            while (m.find()) {
                provinceAndCity = m.group("provinceAndCity");
                String regex2 = "((?<province>[^省]+省|.+自治区|上海市|北京市|天津市|重庆市|上海|北京|天津|重庆)(?<city>.*))";
                Matcher m2 = Pattern.compile(regex2).matcher(provinceAndCity);
                while (m2.find()) {
                    province = m2.group("province");
                    row.put("province", province == null ? "" : province.trim());
                    city = m2.group("city");
                    row.put("city", city == null ? "" : city.trim());
                }
                town = m.group("town");
                row.put("town", town == null ? "" : town.trim());
                table.add(row);
            }
        }
        if (table != null && table.size() > 0) {
            if (StringUtils.isNotBlank(table.get(0).get("province"))) {
                province = table.get(0).get("province");
                //对自治区进行处理
                if (province.contains("自治区")) {
                    if (province.contains("内蒙古")) {
                        province = province.substring(0, 4);
                    } else {
                        province = province.substring(0, 3);
                    }

                }
            }
            if (StringUtils.isNotBlank(province)) {
                if (StringUtils.isNotBlank(table.get(0).get("city"))) {
                    city = table.get(0).get("city");
                    if (city.equals("上海市") || city.equals("重庆市") || city.equals("北京市") || city.equals("天津市")) {
                        province = table.get(0).get("city");
                    }
                } else if (province.equals("上海市") || province.equals("重庆市") || province.equals("北京市") || province.equals("天津市")) {
                    city = province;
                }
                if (StringUtils.isNotBlank(table.get(0).get("town"))) {
                    town = table.get(0).get("town");
                }
                province = province.substring(0, province.length() - 1);

            }

        } else {
            return resultMap;
        }
        resultMap.put("province", province);
        resultMap.put("city", city);
        resultMap.put("district", town);

        return resultMap;
    }

    public static void formatAddress(LBSInfoReq lbsInfoReq) {
        String detailAddress = lbsInfoReq.getDetailAddress();
        if (StringUtils.isNotBlank(detailAddress)) {
            //长度小于8直接拼接省市区
            if (lbsInfoReq.getDetailAddress().length() < 8) {
                detailAddress = formatCity(lbsInfoReq.getProvince()) + formatCity(lbsInfoReq.getCity()) + formatCity(lbsInfoReq.getCountryTown()) + detailAddress;

            } else {
                // 判断homeAddress 字符长度是否>=8 如果满足条件则判断homeAddress中是否包含省市区
                if (detailAddress.contains("省")) {
                    //如只包含一个省则不拼接
                    return;
                } else if (detailAddress.contains("市")) {
                    // 如只包含一个市则拼接一个省在前面
                    detailAddress = formatCity(lbsInfoReq.getProvince()) + detailAddress;
                } else if (detailAddress.contains("区") || detailAddress.contains("县")) {
                    //如果是直辖市，则直接拼接市在前面
                    if (formatCity(lbsInfoReq.getCity()).contains("北京") || formatCity(lbsInfoReq.getCity()).contains("上海") || formatCity(lbsInfoReq.getCity()).contains("天津") || formatCity(lbsInfoReq.getCity()).contains("重庆")) {
                        detailAddress = formatCity(lbsInfoReq.getCity()) + detailAddress;
                    } else {
                        //如只包含一个区或者县，则拼接省市在前面
                        detailAddress = formatCity(lbsInfoReq.getProvince()) + formatCity(lbsInfoReq.getCity()) + detailAddress;
                    }


                } else {
                    //不包括省市区县那么拼接所有的
                    detailAddress = formatCity(lbsInfoReq.getProvince()) + formatCity(lbsInfoReq.getCity()) + formatCity(lbsInfoReq.getCountryTown()) + detailAddress;
                }


            }
            lbsInfoReq.setDetailAddress(detailAddress);
        }

    }

    private static String formatCity(String city) {
        if (StringUtils.isBlank(city)) {
            return "";
        } else {
            return city;
        }
    }

    public static void main(String[] args) {
//        Map<String, String> map = getAddressInfo("广东省深圳市南山区东滨路205号");
//        Map<String, String > map = getAddressInfo("上海市虹口区飞虹路518号");
//        Map<String, String > map = getAddressInfo("河北省廊坊市三河市燕顺路1140号");
//        Map<String, String> map = getAddressInfo("香港特别行政区油尖旺区广华街58号");
//        Map<String, String> map = getAddressInfo("黑龙江省大兴安岭地区呼玛县合兴街");
//        Map<String, String> map = getAddressInfo("江苏省南京市江宁区202县道");
//        Map<String, String> map = getAddressInfo("海南省陵水黎族自治县陵水黎族自治县提蒙大道215号");

//        Map<String, String> map = getAddressInfo("山东省烟台市龙口市062县道");
//        Map<String, String> map = getAddressInfo("新疆维吾尔自治区乌鲁木齐市沙依巴克区阿里山街");
//        Map<String, String> map = getAddressInfo("内蒙古自治区呼伦贝尔市鄂温克族自治旗");
//        Map<String, String> map = getAddressInfo("北京市北京市昌平区");

        Map<String, String> map = getAddressInfo("安徽省池州市贵池区");
        map.entrySet().stream().forEach(item -> {
            System.out.println(item.getKey()+":"+item.getValue());
        });

    }



}
