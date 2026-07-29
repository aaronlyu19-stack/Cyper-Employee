// 本数据 与 乐高进件（cmscommon） 结构保持一致
export default {
  confirmDialog: {
    isShow: true,
    mainButtonText: '确认提交',
    secondaryButtonText: '返回修改',
    titleContent: '请确认身份证信息无误，很重要',
  },
  editable: true,
  idCardBack: {
    backgroundImageUrl: 'https://lattehtml.sit.lattebank.com/cms/imageUrl/jqpcw1tamys.png',
    defaultContent: '请拍摄身份证国徽面',
    trackName: '默认',
  },
  idCardFront: {
    backgroundImageUrl: 'https://lattehtml.sit.lattebank.com/cms/imageUrl/twawt2snjnn.png',
    defaultContent: '请拍摄身份证人像面',
    trackName: '默认',
  },
  isRequired: true,
  modeOptions: [
    {
      text: '自动识别证件信息（推荐）',
      mode: 'SDK',
    },
    {
      text: '从相册中选择正反面照片',
      mode: 'ALBUM',
    },
  ],
  ocrParams: {
    currentSupplier: 'ST',
    retryCount: 1,
    supplierMapping: {
      ST_ALBUM: 'ST_ALBUM',
      ST_SDK: 'ST',
      TC_ALBUM: 'TC_ALBUM',
      TC_SDK: 'TC',
      MEGVII_SDK: 'MEGVII',
      MEGVII_ALBUM: 'MEGVII_ALBUM',
    },
    supplierTypeOrder: ['MEGVII', 'ST', 'TC'],
  },
  permission: {
    detainMessage: '依据《反洗钱法》等规定，基于反欺诈、反洗钱目的本平台需核验身份，请开启相机设备权限',
    guideToSettingMessage: '据《反洗钱法》等规定，基于反欺诈、反洗钱目的本平台需核验身份，请开启相机设备权限',
    isDetain: true,
    isRequired: false,
  },
};

/**
 * 提交给服务端的数据
 */
const submitData = {
  data: {
    birthday: 'C端传 ？？？？',
    idBackPhotoCutting: '特定供应商客户端传',
    address: '江苏省宿迁市宿豫区浦东国际花园南33',
    nation: '汉',
    sex: '男',
    frontImageType: '3',
    nameOrigin: '杨欣源',
    issueGroup: '京市公安局江宁分局',
    idFrontPhotoCutting: '',
    supplier: 'ST C端传？？？？',
    name: '杨欣源',
    backImageType: '3',
    identificationNo: '420101198803187515',
    editType: '弹窗点击时候 传， 看乐高？？？？',
    issueGroupOrigin: '京市公安局江宁分局',
    cardValidDate: '2010.04.05-2030.04.05',
    idBackPhoto: 'hblocalresource: //storage/tmp/localREaource/id',
    cardInfoJson:
      '{"address":"江苏省宿迁市宿豫区浦东国际花园南33","authority":"京市公安局江宁分局","backImageType":"3","birthdayDay":"18","birthdayMonth":"3","birthdayYear":"1988","frontImageType":"3","gender":"男","name":"杨欣源","nameRect":"{\\"bottom\\":69,\\"left\\":94,\\"right\\":163,\\"top\\":48}","nation":"汉","number":"420101198803187515","numberRect":"{\\"bottom\\":297,\\"left\\":165,\\"right\\":411,\\"top\\":273}","photoRect":"{\\"bottom\\":256,\\"left\\":353,\\"right\\":505,\\"top\\":56}","timeLimit":"2010.04.05-2030.04.05"}  需要取特定的字段？？？？？',
    idFrontPhoto: 'hblocalresource: //storage/tmp/localREaource/id',
  },
  pageInitParam: '{"item":"IDENTIFICATION"}',
  loanSupplementUniqueId: '49e5aa73-df0f-431b-aebd-2e96ccb65710',
  correlationId: '4AACE451-CAEF-4916-A393-6B0ABB182CAE',
  event: 'loanIdCard',
};
