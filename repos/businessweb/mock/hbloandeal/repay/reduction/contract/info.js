// 接口文档：http://wiki.caijj.net/pages/viewpage.action?pageId=276097883

export default {
  'POST /apimock/hbloandeal/repay/reduction/contract/info': async (
    _req,
    res,
  ) => {
    await new Promise((resolve) => {
      setTimeout(resolve, 1000);
    });

    if (Math.random() < 0.1) {
      res.status(500).end();
    } else {
      res.json({
        contractContentResp: {
          contractContentList: [htmlStr, htmlStr],
        },
      });
    }
  },
};

const htmlStr = `
<div class="container typo"><p style="text-align:center"><strong><span style="font-size:24px">用户人脸信息使用授权书</span></strong></p>

<p>&nbsp;&nbsp;</p>

<p><strong>本授权书一经您点击确认“刷脸认证”即代表您自愿以电子协议的形式签署本授权书并同意本授权书项下所述条款，本授权书即生效。与此同时您授权我们（即指还呗平台的运营方——重庆市分众小额贷款有限公司及上海数禾信息科技有限公司，以下简称我们）基于签署本授权书的目的使用您的电子签章。请您点击确认前认真阅读并充分理解授权书所涉及的内容。如您对授权书有任何疑问，您可咨询客服进行处理。如您不同意本授权书的内容，请您不要进行后续操作。</strong></p>

<p><strong>（还呗平台，包括网站、各移动客户端APP、小程序、H5界面及其他信息平台，以下简称“本平台”。）</strong></p>

<p>&nbsp;</p>

<p><strong>一、人脸信息的收集、使用、共享</strong></p>

<p>您同意并授权我们在如下场景下基于如下目的通过第三方服务商（SDK供应商）采集、使用、共享您的人脸数据信息。</p>

<p>&nbsp;</p>

<table align="center" border="1" cellspacing="0" class="MsoTableGrid" style="border-collapse:collapse; border:1.0000pt solid windowtext; font-family:等线; font-size:10pt; width:410.8500pt">
	<tbody>
		<tr>
			<td>
			<p><strong>收集场景</strong></p>
			</td>
			<td>
			<p><strong>使用</strong></p>
			</td>
			<td>
			<p><strong>目的</strong></p>
			</td>
			<td>
			<p><strong>人脸信息共享第三方情况</strong></p>
			</td>
		</tr>
		<tr>
			<td style="vertical-align:top; width:70.6500pt">
			<p style="margin-left:0pt; margin-right:0pt; text-align:justify"><span style="font-size:10.5pt"><span style="font-family:等线"><span style="font-size:10.0000pt"><span style="font-family:等线"><span style="font-family:等线">登录（使用人脸登录功能</span>-仅限ios系统）</span></span></span></span></p>
			</td>
			<td style="vertical-align:top; width:70.8500pt">
			<p style="margin-left:0pt; margin-right:0pt; text-align:justify"><span style="font-size:10.5pt"><span style="font-family:等线"><span style="font-size:10.0000pt"><span style="font-family:等线">将其与ios设备中人脸信息进行比对核验</span></span></span></span></p>
			</td>
			<td style="vertical-align:top; width:92.1500pt">
			<p style="margin-left:0pt; margin-right:0pt; text-align:justify"><span style="font-size:10.5pt"><span style="font-family:等线"><span style="font-size:10.0000pt"><span style="font-family:等线"><span style="font-family:等线">为了验证您的身份，保障您的账户安全</span></span></span></span></span></p>
			</td>
			<td style="vertical-align:top; width:177.2000pt">
			<p style="margin-left:0pt; margin-right:0pt; text-align:justify"><span style="font-size:10.5pt"><span style="font-family:等线"><span style="font-size:10.0000pt"><span style="font-family:等线">I</span></span><span style="font-size:10.0000pt"><span style="font-family:等线">OS</span></span><span style="font-size:10.0000pt"><span style="font-family:等线">系统自带功能，不涉及存储信息，不涉及共享给第三方</span></span></span></span></p>
			</td>
		</tr>
		<tr>
			<td style="height:57.3500pt; vertical-align:top; width:70.6500pt">
			<p style="margin-left:0pt; margin-right:0pt; text-align:justify"><span style="font-size:10.5pt"><span style="font-family:等线"><span style="font-size:10.0000pt"><span style="font-family:等线">登录（更换新设备）、重置登录密码</span></span></span></span></p>
			</td>
			<td rowspan="2" style="height:57.3500pt; vertical-align:top; width:70.8500pt">
			<p style="margin-left:0pt; margin-right:0pt; text-align:justify"><span style="font-size:10.5pt"><span style="font-family:等线"><span style="font-size:10.0000pt"><span style="font-family:等线">将其与该用户账户实名认证留存的人脸信息进行比对核验</span></span></span></span></p>

			<p style="margin-left:0pt; margin-right:0pt; text-align:justify">&nbsp;</p>
			</td>
			<td style="height:57.3500pt; vertical-align:top; width:92.1500pt">
			<p style="margin-left:0pt; margin-right:0pt; text-align:justify"><span style="font-size:10.5pt"><span style="font-family:等线"><span style="font-size:10.0000pt"><span style="font-family:等线">为了验证您的身份，反欺诈，保障您的账户安全</span></span></span></span></p>
			</td>
			<td rowspan="2" style="height:57.3500pt; vertical-align:top; width:177.2000pt">
			<p style="margin-left:0pt; margin-right:0pt; text-align:justify"><span style="font-size:10.5pt"><span style="font-family:等线"><span style="font-size:10.0000pt"><span style="font-family:等线">第三方服务方</span></span><span style="font-size:10.0000pt"><span style="font-family:等线">：</span></span><span style="font-size:10.0000pt"><span style="font-family:等线">包括但不限于</span></span><span style="font-size:10.0000pt"><span style="font-family:等线">深圳市商汤科技有限公司或腾讯云计算（北京）有限责任公司</span></span><span style="font-size:10.0000pt"><span style="font-family:等线">或北京旷视科技有限公司</span></span><span style="font-size:10.0000pt"><span style="font-family:等线">（以具体对您进行识别的SDK</span></span><span style="font-size:10.0000pt"><span style="font-family:等线">，</span></span><span style="font-size:10.0000pt"><span style="font-family:等线">为</span></span><span style="font-size:10.0000pt"><span style="font-family:等线">您提供服务的第三方为</span></span><span style="font-size:10.0000pt"><span style="font-family:等线">准）</span></span></span></span></p>
			</td>
		</tr>
		<tr>
			<td style="vertical-align:top; width:70.6500pt">
			<p style="margin-left:0pt; margin-right:0pt; text-align:justify"><span style="font-size:10.5pt"><span style="font-family:等线"><span style="font-size:10.0000pt"><span style="font-family:等线">设置交易密码、重置交易密码</span></span></span></span></p>
			</td>
			<td style="vertical-align:top; width:92.1500pt">
			<p style="margin-left:0pt; margin-right:0pt; text-align:justify"><span style="font-size:10.5pt"><span style="font-family:等线"><span style="font-size:10.0000pt"><span style="font-family:等线">为了反欺诈，验证您的身份，保障您的交易安全的需要</span></span></span></span></p>
			</td>
		</tr>
		<tr>
			<td style="vertical-align:top; width:70.6500pt">
			<p style="margin-left:0pt; margin-right:0pt; text-align:justify"><span style="font-size:10.5pt"><span style="font-family:等线"><span style="font-size:10.0000pt"><span style="font-family:等线">人脸支付/（交易）人脸验证（暂仅限I</span></span><span style="font-size:10.0000pt"><span style="font-family:等线">OS</span></span><span style="font-size:10.0000pt"><span style="font-family:等线">系统）</span></span></span></span></p>
			</td>
			<td style="vertical-align:top; width:70.8500pt">
			<p style="margin-left:0pt; margin-right:0pt; text-align:justify"><span style="font-size:10.5pt"><span style="font-family:等线"><span style="font-size:10.0000pt"><span style="font-family:等线">将其与该用户账户留存的人脸信息进行比对核验</span></span></span></span></p>
			</td>
			<td style="vertical-align:top; width:92.1500pt">
			<p style="margin-left:0pt; margin-right:0pt; text-align:justify"><span style="font-size:10.5pt"><span style="font-family:等线"><span style="font-size:10.0000pt"><span style="font-family:等线">为了验证您的身份，保障您的交易安全</span></span></span></span></p>
			</td>
			<td style="vertical-align:top; width:177.2000pt">
			<p style="margin-left:0pt; margin-right:0pt; text-align:justify"><span style="font-size:10.5pt"><span style="font-family:等线"><span style="font-size:10.0000pt"><span style="font-family:等线">I</span></span><span style="font-size:10.0000pt"><span style="font-family:等线">OS</span></span><span style="font-size:10.0000pt"><span style="font-family:等线">系统自带功能，不涉及存储信息</span></span></span></span></p>

			<p style="margin-left:0pt; margin-right:0pt; text-align:justify"><span style="font-size:10.5pt"><span style="font-family:等线"><span style="font-size:10.0000pt"><span style="font-family:等线">不涉及共享给第三方</span></span></span></span></p>
			</td>
		</tr>
	</tbody>
</table>

<p><strong>注：特别的，如您的行为涉嫌违法违规或侵害本平台利益或第三方利益(包括但不限于贷款逾期、涉嫌诈骗、洗钱等违法犯罪活动)，根据可适用的法律法规、法律程序的要求、强制性的行政或司法要求所必须，为了确认您的身份，我们会将您的的人脸数据信息作为证据等提供给公安机关、司法机关、仲裁机关、金融监管机构及其他相关机构。</strong></p>

<p>&nbsp;&nbsp;</p>

<p>用户（姓名）：&nbsp;以合同生成为准</p>

<p>身份证号：&nbsp; &nbsp;&nbsp;以合同生成为准</p>

<p>手机号 ：&nbsp; &nbsp; &nbsp;以合同生成为准</p></div>
`;
