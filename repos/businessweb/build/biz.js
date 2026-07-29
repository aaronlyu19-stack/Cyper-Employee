// build 之后，处理业务包

const fs = require('fs');
const util = require('util');
const shell = require('shelljs');
const { name: appName, version: appVersion, versionKey: appVersionKey } = require('../package.json');
const { formatVersionForMPaaS } = require('@shuhejs/utils');

const readFile = util.promisify(fs.readFile);
const writeFile = util.promisify(fs.writeFile);
const copyFile = util.promisify(fs.copyFile);

// 业务包环境配置
const config = {
  dev: '20201124',
  sit: '20201124',
  prod: '20201124',
};

function genCommitInfo(dist) {
  // 获取打包是相关信息 commit user branch 等信息
  const commitInfo = shell.exec(
    `
  git rev-parse --short HEAD \
  && git symbolic-ref --short -q HEAD \
  && git config user.name \
  && git config user.email \
  && date '+%Y-%m-%d %H:%M:%S' \
  && echo "\n\n\ngit last log:\n" \
  && (git log -1 | cat) \
  `,
    { silent: true },
  ).stdout;

  // console.log(commitInfo);
  shell.exec(`echo "${commitInfo}" > ${dist}/readme.txt`);
  shell.exec(`echo "\n\n\ngit status:\n" >> ${dist}/readme.txt`);
  shell.exec(`git status >> ${dist}/readme.txt`);
}

const reg = new RegExp(/{{(.*?)}}/g);
function compileTpl(tpl, data) {
  return ('' + tpl).replace(reg, function (match, $1) {
    const val = data[$1];
    if (!val) {
      throw `[ERROR] [mPaaS config] ${$1} is not defined`;
    }
    return data[$1];
  });
}

async function run(env = 'prod') {
  try {
    const current = config[env];

    console.log(`\n\n ======== 注意，你需要执行 npm run offline ======== \n\n`);

    const dist = './zip/';
    const distBiz = `${dist}/${env}/${current}`;
    shell.exec(`rm -rf ${dist}`);
    shell.exec(`mkdir -p ${distBiz}`);
    shell.exec(`cp -R ./dist ${distBiz}/${appName}/`);

    genCommitInfo(distBiz);

    const version = formatVersionForMPaaS(appVersion);

    const mPaasConfig = {
      appId: current,
      appName,
      appVersion: version,
      appVersionKey,
    };
    const data1 = await readFile(`./config/mpaas/moduleInfo.json`, 'utf8');
    await writeFile(`${distBiz}/moduleInfo.json`, compileTpl(data1, mPaasConfig));

    const data2 = await readFile(`./config/mpaas/pageInfo.json`, 'utf8');
    await writeFile(`${distBiz}/pageInfo.json`, compileTpl(data2, mPaasConfig));
    // console.log('生成路由文件成功')

    // 下载完成后打包
    // zip -rq ./zip/global ./zip/global
    shell.exec(`cd ./zip/${env} && zip -rqmu ../${env}/${current}.zip ${current}`);
    // shell.exec(`rm -rf ./zip/${current}`);

    console.log('业务包打包完成');
  } catch (err) {
    console.log(err);
  }
}

run();
