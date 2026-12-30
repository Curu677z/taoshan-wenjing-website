/* ============================================================
   陶山文景 × 利平源泥料厂 · 前台交互与 Spring Boot 3 API 联调
   说明：优先请求 /api/public/* 从 MySQL 8 读取真实数据；
        若仅打开静态页面（未启动后端），自动平滑降级到内置演示数据。
   ============================================================ */

const FALLBACK_CLAYS = [
  {
    id: 1,
    clayKey: "dicaoqing",
    code: "LPY-ZN-01",
    name: "原矿底槽清",
    series: "紫泥系",
    tagline: "鸡眼密布，温润沉稳，最受茶客青睐的经典紫泥",
    meshSpec: "40 目 / 60 目（支持定制）",
    agingPeriod: "陈腐 24 个月以上",
    teaPairing: "普洱熟茶、老白茶、红茶、黑茶",
    shrinkageRate: "约 11.5%",
    originNote: "取自优质紫泥矿层底部，矿料天然含浅色“鸡眼”颗粒，透气性与保温性兼备，泡养后包浆温润如玉。",
    swatchColor: "#5A3D36",
    temps: [
      { tempLabel: "1165°C 轻窑", swatchColor: "#6C4A41", firingDesc: "呈温暖猪肝红褐色，颗粒感显露，透气性高，适合快速出香与新手开养。" },
      { tempLabel: "1185°C 标准窑", swatchColor: "#573B34", firingDesc: "呈沉稳紫褐带微红调，玉质感与砂感平衡，为陶山文景经典壶型常用窑温。" },
      { tempLabel: "1205°C 高窑", swatchColor: "#432C27", firingDesc: "呈深栗紫青色调，胎质更致密，敲击声清越，久养后呈现古朴沉静的光泽。" }
    ]
  },
  {
    id: 2,
    clayKey: "laoduanni",
    code: "LPY-DN-02",
    name: "原矿老段泥",
    series: "段泥系",
    tagline: "古朴金沙质感，宜壶宜宠，盘玩变化极为迷人",
    meshSpec: "40 目粗砂 / 50 目中砂",
    agingPeriod: "陈腐 18 个月以上",
    teaPairing: "绿茶、生普、黄茶、白茶及茶宠盘玩",
    shrinkageRate: "约 10.8%",
    originNote: "紫泥与本山绿泥天然共生矿，砂粒层次丰富。制作文创茶宠与素器极具质朴古意，长期茶汤淋养温润金黄。",
    swatchColor: "#C4A375",
    temps: [
      { tempLabel: "1165°C 轻窑", swatchColor: "#D0B488", firingDesc: "米黄偏暖杏色调，粗砂颗粒分明，质感松透古朴。" },
      { tempLabel: "1185°C 标准窑", swatchColor: "#BE9C6D", firingDesc: "经典老段米金暖色，细看隐现红褐与墨色星点，茶宠与素壶发色最佳。" },
      { tempLabel: "1205°C 高窑", swatchColor: "#A48155", firingDesc: "发色偏古铜青黄，老味十足，茶汤滋养后极易呈现温润玉化感。" }
    ]
  },
  {
    id: 3,
    clayKey: "zhuni",
    code: "LPY-HN-03",
    name: "原矿朱泥",
    series: "红泥系",
    tagline: "娇艳而不贼亮，结晶度高，逼香聚韵利器",
    meshSpec: "60 目细炼",
    agingPeriod: "陈腐 18 个月以上",
    teaPairing: "武夷岩茶、安溪铁观音、凤凰单丛、台湾乌龙",
    shrinkageRate: "约 18% – 22%",
    originNote: "红泥中的娇贵品种，收缩率大、烧成难度高，天然形成细密微皱质感。泡高香型乌龙茶汤感饱满、扬香清锐。",
    swatchColor: "#B2462F",
    temps: [
      { tempLabel: "1135°C 轻窑", swatchColor: "#C45B3E", firingDesc: "呈明亮橘红朱砂调，色泽鲜活清雅。" },
      { tempLabel: "1155°C 标准窑", swatchColor: "#AD432C", firingDesc: "纯正温润海棠红，带细腻自然水光而非化工贼亮，为西施等小品壶首选。" },
      { tempLabel: "1175°C 高窑", swatchColor: "#913421", firingDesc: "深朱微紫，结晶度更高，聚香锁味表现更为突出。" }
    ]
  },
  {
    id: 4,
    clayKey: "jiangponi",
    code: "LPY-JP-04",
    name: "原矿降坡泥",
    series: "共生矿",
    tagline: "红黄相间如夕阳余晖，砂质丰富，油润易养",
    meshSpec: "40 目自然颗粒",
    agingPeriod: "陈腐 18 个月以上",
    teaPairing: "生普、乌龙茶、红茶、老铁观音",
    shrinkageRate: "约 11.2%",
    originNote: "紫泥、红泥、段泥三色天然共生，炼制后自带金黄与铁红砂点，质感立体感强，泡茶顺滑回甘快。",
    swatchColor: "#B36F46",
    temps: [
      { tempLabel: "1165°C 轻窑", swatchColor: "#C48256", firingDesc: "暖橙黄调突出，红黄双色砂粒对比清朗。" },
      { tempLabel: "1185°C 标准窑", swatchColor: "#AE6B42", firingDesc: "温厚夕阳红褐色，砂面细腻有骨感，兼顾观赏性与实用性。" },
      { tempLabel: "1205°C 高窑", swatchColor: "#945633", firingDesc: "深棕红调更显沉稳，油润度明显提升。" }
    ]
  },
  {
    id: 5,
    clayKey: "qingshuini",
    code: "LPY-ZN-05",
    name: "原矿清水紫泥",
    series: "纯紫泥",
    tagline: "不加拼配的本真紫泥，百搭耐看，日常口粮壶典范",
    meshSpec: "50 目",
    agingPeriod: "陈腐 12 个月以上",
    teaPairing: "不挑茶类，普洱、红茶、乌龙皆宜",
    shrinkageRate: "约 11.0%",
    originNote: "单一原矿直接粉碎过目炼制，泥性稳定温和、发色淳朴，是制作实用茶壶、办公会议杯与大批量定制礼盒的稳健之选。",
    swatchColor: "#765145",
    temps: [
      { tempLabel: "1165°C 轻窑", swatchColor: "#896154", firingDesc: "偏暖红砖褐，温润亲和。" },
      { tempLabel: "1185°C 标准窑", swatchColor: "#724E42", firingDesc: "经典栗红紫褐色，久泡后由润转亮，极为耐看。" },
      { tempLabel: "1205°C 高窑", swatchColor: "#5C3E35", firingDesc: "色泽深沉内敛，商务器物沉稳大气。" }
    ]
  },
  {
    id: 6,
    clayKey: "benshanlv",
    code: "LPY-LN-06",
    name: "原矿本山绿泥",
    series: "绿泥系",
    tagline: "清雅米青如宣纸初染，细润清透，文人雅器专属",
    meshSpec: "60 目细砂",
    agingPeriod: "陈腐 24 个月以上",
    teaPairing: "绿茶、白茶、轻焙火乌龙",
    shrinkageRate: "约 12.2%",
    originNote: "烧前呈淡绿，烧后化为温雅米黄微青色，气质文静清雅，极适合搭配浅发酵茶类及文人小品器。",
    swatchColor: "#C5B082",
    temps: [
      { tempLabel: "1165°C 轻窑", swatchColor: "#D3C298", firingDesc: "淡雅米白色，宛若宣纸素笺。" },
      { tempLabel: "1185°C 标准窑", swatchColor: "#C2AC7E", firingDesc: "清润米青黄，细腻柔和，文人气息浓郁。" },
      { tempLabel: "1205°C 高窑", swatchColor: "#AE9567", firingDesc: "微泛古玉青黄，胎质紧密温润。" }
    ]
  }
];

const FALLBACK_VESSELS = [
  {
    id: 1,
    skuCode: "TSWJ-TP-001",
    name: "经典景舟石瓢",
    category: "teapot",
    categoryLabel: "经典紫砂壶",
    clayKey: "dicaoqing",
    clayName: "原矿底槽清",
    claySwatchColor: "#5A3D36",
    capacity: "约 210cc",
    craftDesc: "传统手工成型 · 球孔出水",
    teaPairing: "熟普 / 老白茶 / 祁门红茶",
    priceText: "详询客服",
    summary: "器型骨肉亭匀，直流炮嘴出水爽利断水干脆，选用利平源陈腐底槽清，颗粒温润。",
    details: "器身呈经典金字塔稳定结构，拿捏趁手不烫手；口盖严密，倾倒不落帽。底槽清透气性强，长期冲泡熟普与红茶，茶汤更显醇厚顺滑。",
    coverImage: "assets/pot-shipiao.jpg"
  },
  {
    id: 2,
    skuCode: "TSWJ-TP-002",
    name: "文景小品西施",
    category: "teapot",
    categoryLabel: "经典紫砂壶",
    clayKey: "zhuni",
    clayName: "原矿朱泥",
    claySwatchColor: "#B2462F",
    capacity: "约 160cc",
    craftDesc: "传统手工成型 · 独饮/对饮",
    teaPairing: "武夷岩茶 / 凤凰单丛 / 铁观音",
    priceText: "详询客服",
    summary: "壶身圆润饱满，倒把灵动趁手；原矿朱泥高密聚香，尤其适合冲泡高香乌龙茶。",
    details: "160cc 黄金小容量，一至二人品茗恰到好处。选用利平源 60 目原矿朱泥烧制，自然温润光泽，开汤扬香迅速，回甘清晰。",
    coverImage: "assets/pot-xishi.jpg"
  },
  {
    id: 3,
    skuCode: "TSWJ-WC-001",
    name: "「纳福」老段泥茶宠组",
    category: "teapet",
    categoryLabel: "紫砂文创 & 茶宠",
    clayKey: "laoduanni",
    clayName: "原矿老段泥",
    claySwatchColor: "#C4A375",
    capacity: "案头小品 · 可养变色",
    craftDesc: "原矿泥塑手工修坯",
    teaPairing: "全茶类茶汤浇养 / 案头手盘",
    priceText: "详询客服",
    summary: "摒弃廉价树脂灌浆，以利平源 40 目老段泥精雕萌猫与仿真核桃，越养越温润。",
    details: "陶山文景人气文创系列。采用透气原矿老段泥高温烧成，表面保留天然砂感与手塑温度；随日常茶汤淋养或手盘摩挲，逐步呈现古朴金润包浆，兼具观赏与治愈感。",
    coverImage: "assets/teapet-duanni.jpg"
  },
  {
    id: 4,
    skuCode: "TSWJ-GF-001",
    name: "「山景」一壶二杯商务礼盒",
    category: "giftset",
    categoryLabel: "茶席 & 商务礼盒",
    clayKey: "dicaoqing",
    clayName: "原矿底槽清",
    claySwatchColor: "#5A3D36",
    capacity: "壶 220cc + 双品茗杯",
    craftDesc: "原矿器物 · 麻布礼盒定制",
    teaPairing: "商务会客 / 企事业伴手礼",
    priceText: "支持批量报价",
    summary: "宣纸麻布质感定制礼盒，内配经典紫砂壶、双杯与小茶仓，支持盒面 LOGO 烫金与器身刻绘。",
    details: "专为企事业单位节庆馈赠、茶空间伴手礼及商务接待打造。内衬防震环保纸浆托盘，长途寄送稳妥安心；支持按预算切换紫泥、老段泥或降坡泥配置。",
    coverImage: "assets/giftbox.jpg"
  },
  {
    id: 5,
    skuCode: "TSWJ-TP-003",
    name: "降坡泥素韵仿古",
    category: "teapot",
    categoryLabel: "经典紫砂壶",
    clayKey: "jiangponi",
    clayName: "原矿降坡泥",
    claySwatchColor: "#B36F46",
    capacity: "约 240cc",
    craftDesc: "传统手工成型 · 聚饮适中",
    teaPairing: "生普 / 老铁观音 / 乌龙茶",
    priceText: "详询客服",
    summary: "鼓腹饱满张力十足，利平源原矿降坡泥自带红黄双色砂粒，油润易养。",
    details: "宽口设计便于投茶与清理茶渣，三至五人围炉品茗从容不迫。降坡泥砂感立体却不粗糙，初泡即有温润手感，日常口粮与入门收藏两相宜。",
    coverImage: "assets/hero-teapot.jpg"
  },
  {
    id: 6,
    skuCode: "TSWJ-WC-002",
    name: "原矿手盘核桃文创礼盒",
    category: "teapet",
    categoryLabel: "紫砂文创 & 茶宠",
    clayKey: "laoduanni",
    clayName: "原矿老段泥",
    claySwatchColor: "#C4A375",
    capacity: "一对装 · 随身文玩",
    craftDesc: "原矿老段泥精雕烧制",
    teaPairing: "办公解压 / 茶席雅玩 / 礼赠",
    priceText: "详询客服",
    summary: "仿真文玩核桃肌理，原矿段泥不怕干裂虫蛀，茶汤润养与掌心盘玩皆宜。",
    details: "专为年轻茶友与文创礼赠打造的轻量伴手礼。相比天然核桃更易打理，保留紫砂特有温润矿感，支持搭配企业定制礼盒作为会议纪念品。",
    coverImage: "assets/teapet-duanni.jpg"
  }
];

const CHANNEL_CONFIG = {
  retail: {
    hint: "对接主体：<strong>宜兴陶山文景文化创意有限公司</strong> — 可预约看自然光实拍、出水断水视频，按常喝茶类推荐泥料与容量。",
    fields: `
      <label class="form-field">
        <span>意向品类</span>
        <select name="interest">
          <option value="经典紫砂壶">经典紫砂壶（日常实用 / 进阶品鉴）</option>
          <option value="紫砂文创与趣味茶宠">紫砂文创与趣味茶宠</option>
          <option value="茶席器物与礼盒">茶席器物与自用礼盒</option>
        </select>
      </label>
      <label class="form-field">
        <span>常喝茶类 / 预算参考</span>
        <input type="text" name="preference" placeholder="如：常喝岩茶或普洱，预算 500–1500 元" />
      </label>
    `,
    placeholder: "可写下您喜欢的器型（石瓢/西施等）、容量需求，或想看哪款茶宠的细节实拍……"
  },
  custom: {
    hint: "对接主体：<strong>宜兴陶山文景文化创意有限公司（B 端定制与批发）</strong> — 支持刻绘、LOGO 烫金礼盒、文创联名及渠道拿货。",
    fields: `
      <label class="form-field">
        <span>定制 / 合作类型</span>
        <select name="interest">
          <option value="企业商务礼盒定制">企业商务礼盒（LOGO / 刻绘）</option>
          <option value="渠道批发 / 1688 长期供货">茶馆 / 电商渠道批发拿货</option>
          <option value="文创茶宠 IP 来图开发">文创茶宠 / 摆件来图开模</option>
        </select>
      </label>
      <label class="form-field">
        <span>预计数量与交付时间</span>
        <input type="text" name="preference" placeholder="如：100 套礼盒，下月中旬前交付" />
      </label>
    `,
    placeholder: "请简述定制场景、单套预算范围及是否需要刻字/印制企业 LOGO……"
  },
  clay: {
    hint: "对接主体：<strong>宜兴市丁蜀镇利平源泥料厂</strong> — 原矿泥料炼制、烧成试片样本出售、目数与配方定制。",
    fields: `
      <label class="form-field">
        <span>意向原矿泥料</span>
        <select name="interest" id="claySelectField">
          <option value="原矿泥料试片样本套装">原矿泥料试片样本套装（全系列对照）</option>
        </select>
      </label>
      <label class="form-field">
        <span>需求类型 / 目数</span>
        <input type="text" name="preference" placeholder="如：40 目炼泥 100 斤 / 索取烧成试片样本" />
      </label>
    `,
    placeholder: "请说明您的用途（陶手制壶、工作室备料、教学标本等）以及常用窑温与目数偏好……"
  }
};

// 状态管理
const state = {
  backendOnline: false,
  clays: [...FALLBACK_CLAYS],
  vessels: [...FALLBACK_VESSELS],
  category: "all",
  clayFilter: "all",
  activeClayKey: "dicaoqing",
  activeTempIndex: 1,
  activeChannel: "retail",
  sourceRef: ""
};

// DOM 引用
const vesselsGrid = document.getElementById("vesselsGrid");
const claySwatchGrid = document.getElementById("claySwatchGrid");
const clayDetailPanel = document.getElementById("clayDetailPanel");
const vesselModal = document.getElementById("vesselModal");
const modalBody = document.getElementById("modalBody");
const modalClose = document.getElementById("modalClose");
const channelHint = document.getElementById("channelHint");
const dynamicFields = document.getElementById("dynamicFields");
const inquiryMessage = document.getElementById("inquiryMessage");
const inquiryForm = document.getElementById("inquiryForm");
const formSuccess = document.getElementById("formSuccess");
const formSuccessText = document.getElementById("formSuccessText");

function getClayByKey(clayKey) {
  return state.clays.find((c) => c.clayKey === clayKey) || state.clays[0];
}

function escapeHtml(str) {
  if (str == null) return "";
  return String(str)
    .replace(/&/g, "&amp;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;")
    .replace(/"/g, "&quot;");
}

/* ============================================================
   加载后端数据（MySQL 8 / Spring Boot 3），离线时自动降级
   ============================================================ */
async function loadBackendData() {
  try {
    const [clayRes, vesselRes] = await Promise.all([
      fetch("/api/public/clays"),
      fetch("/api/public/vessels")
    ]);
    if (!clayRes.ok || !vesselRes.ok) throw new Error("Backend unavailable");

    const clayJson = await clayRes.json();
    const vesselJson = await vesselRes.json();

    if (clayJson.code === 0 && Array.isArray(clayJson.data) && clayJson.data.length > 0) {
      state.clays = clayJson.data;
      state.activeClayKey = state.clays[0].clayKey;
    }
    if (vesselJson.code === 0 && Array.isArray(vesselJson.data)) {
      state.vessels = vesselJson.data;
    }
    state.backendOnline = true;
    const privacyHint = document.querySelector(".form-privacy");
    if (privacyHint) {
      privacyHint.textContent = "已连接后台数据库 · 提交后将即时同步至陶山文景 / 利平源跟进列表";
    }
  } catch (err) {
    state.backendOnline = false;
  }

  renderClayFilterChips();
  renderVessels();
  renderClaySwatches();
  renderClayDetail();
  setInquiryChannel(state.activeChannel);
}

function renderClayFilterChips() {
  const container = document.querySelector(".clay-filter-group");
  if (!container) return;
  const topClays = state.clays.slice(0, 5);
  container.innerHTML = `
    <span class="filter-label">泥料筛选：</span>
    <button type="button" class="chip-btn ${state.clayFilter === "all" ? "active" : ""}" data-clay-filter="all">全部</button>
    ${topClays
      .map(
        (c) =>
          `<button type="button" class="chip-btn ${state.clayFilter === c.clayKey ? "active" : ""}" data-clay-filter="${escapeHtml(c.clayKey)}">${escapeHtml(c.name.replace("原矿", ""))}</button>`
      )
      .join("")}
  `;

  container.querySelectorAll(".chip-btn").forEach((btn) => {
    btn.addEventListener("click", () => {
      state.clayFilter = btn.dataset.clayFilter;
      container.querySelectorAll(".chip-btn").forEach((b) => b.classList.remove("active"));
      btn.classList.add("active");
      renderVessels();
    });
  });
}

/* ============================================================
   渲染：陶山文景器物卡片
   ============================================================ */
function renderVessels() {
  const filtered = state.vessels.filter((item) => {
    const matchCategory = state.category === "all" || item.category === state.category;
    const matchClay = state.clayFilter === "all" || item.clayKey === state.clayFilter;
    return matchCategory && matchClay;
  });

  if (filtered.length === 0) {
    vesselsGrid.innerHTML = `
      <div class="empty-state">
        当前筛选组合暂无示范器物，点击“全部器物”或切换泥料查看，也可直接联系我们按指定利平源泥料定制烧制。
      </div>
    `;
    return;
  }

  vesselsGrid.innerHTML = filtered
    .map((item) => {
      const clayColor = item.claySwatchColor || "#6B4C43";
      const clayShort = (item.clayName || "原矿泥料").replace("原矿", "");
      const soldTag = item.status === 2 ? " · 已结缘" : "";
      return `
        <article class="vessel-card" data-vessel-id="${item.id}" tabindex="0">
          <div class="vessel-media">
            <img src="${escapeHtml(item.coverImage)}" alt="${escapeHtml(item.name)}" loading="lazy" />
            <span class="vessel-cat-badge">${escapeHtml(item.categoryLabel)}${soldTag}</span>
          </div>
          <div class="vessel-content">
            <div class="vessel-top-row">
              <h3 class="vessel-name">${escapeHtml(item.name)}</h3>
              <span class="vessel-spec-mini">${escapeHtml(item.capacity || "")}</span>
            </div>
            <p class="vessel-summary">${escapeHtml(item.summary || "")}</p>
            <div class="vessel-footer">
              <span class="clay-source-tag">
                <span class="clay-dot" style="background:${escapeHtml(clayColor)}"></span>
                利平源 · ${escapeHtml(clayShort)}
              </span>
              <span class="vessel-more">查看与溯源 →</span>
            </div>
          </div>
        </article>
      `;
    })
    .join("");
}

/* ============================================================
   渲染：利平源泥料色卡与窑温试片档案
   ============================================================ */
function renderClaySwatches() {
  claySwatchGrid.innerHTML = state.clays
    .map((clay) => {
      const active = clay.clayKey === state.activeClayKey ? "active" : "";
      return `
        <button type="button" class="clay-swatch-btn ${active}" data-clay-select="${escapeHtml(clay.clayKey)}">
          <span class="swatch-tile-mini" style="background-color:${escapeHtml(clay.swatchColor || "#6B4C43")}"></span>
          <span class="swatch-info">
            <strong>${escapeHtml(clay.name)}</strong>
            <span>${escapeHtml(clay.series || "")}</span>
          </span>
        </button>
      `;
    })
    .join("");
}

function renderClayDetail() {
  const clay = getClayByKey(state.activeClayKey);
  if (!clay) return;
  const temps = Array.isArray(clay.temps) && clay.temps.length > 0
    ? clay.temps
    : [{ tempLabel: "标准窑温", swatchColor: clay.swatchColor || "#6B4C43", firingDesc: clay.originNote || "原矿自然发色，温润透气。" }];
  const safeIndex = Math.min(state.activeTempIndex, temps.length - 1);
  const temp = temps[safeIndex];
  const relatedVessels = state.vessels.filter((v) => v.clayKey === clay.clayKey);

  const relatedHtml = relatedVessels.length
    ? relatedVessels
        .map(
          (v) =>
            `<button type="button" class="related-chip" data-open-vessel="${v.id}">${escapeHtml(v.name)} →</button>`
        )
        .join("")
    : `<span class="related-label">支持按此原矿泥料定制器型与试片样本</span>`;

  clayDetailPanel.innerHTML = `
    <div>
      <div class="clay-detail-top">
        <div>
          <span class="clay-detail-code">${escapeHtml(clay.code)} · ${escapeHtml(clay.series || "")}</span>
          <h3 class="clay-detail-title">${escapeHtml(clay.name)}</h3>
          <p class="section-subtitle" style="font-size:0.88rem;margin-top:4px;">${escapeHtml(clay.tagline || "")}</p>
        </div>
        <div class="fired-tile-preview">
          <div class="fired-tile-square" style="background-color:${escapeHtml(temp.swatchColor || clay.swatchColor)};"></div>
          <span class="fired-tile-caption">试片发色示意</span>
        </div>
      </div>

      <div class="temp-switcher" style="margin:18px 0 12px;">
        <span class="temp-switcher-label">窑温发色对照：</span>
        ${temps
          .map(
            (t, idx) =>
              `<button type="button" class="temp-btn ${idx === safeIndex ? "active" : ""}" data-temp-index="${idx}">${escapeHtml(t.tempLabel)}</button>`
          )
          .join("")}
      </div>
      <p class="temp-note">${escapeHtml(temp.firingDesc || "")}</p>

      <p style="margin:14px 0 18px;font-size:0.88rem;color:var(--ink-secondary);">${escapeHtml(clay.originNote || "")}</p>

      <div class="clay-specs-grid">
        <div class="spec-cell">
          <span>常规目数</span>
          <strong>${escapeHtml(clay.meshSpec || "可按需定制")}</strong>
        </div>
        <div class="spec-cell">
          <span>陈腐周期</span>
          <strong>${escapeHtml(clay.agingPeriod || "自然陈腐")}</strong>
        </div>
        <div class="spec-cell">
          <span>参考收缩率</span>
          <strong>${escapeHtml(clay.shrinkageRate || "详询泥料厂")}</strong>
        </div>
      </div>
    </div>

    <div>
      <div class="clay-related-vessels" style="margin-bottom:16px;">
        <span class="related-label">陶山文景同泥料成品：</span>
        ${relatedHtml}
      </div>

      <div class="clay-detail-actions">
        <button type="button" class="btn btn-primary btn-sm" data-request-clay="${escapeHtml(clay.name)}">
          索取「${escapeHtml(clay.name)}」样本 / 询价
        </button>
        <span class="clay-supply-note">宜兴市丁蜀镇利平源泥料厂直供 · 可寄原矿与烧成试片</span>
      </div>
    </div>
  `;
}

/* ============================================================
   器物详情弹窗（含一键溯源至利平源泥料）
   ============================================================ */
function openVesselModal(vesselId) {
  const item = state.vessels.find((v) => String(v.id) === String(vesselId));
  if (!item) return;

  modalBody.innerHTML = `
    <div class="modal-grid">
      <div class="modal-media">
        <img src="${escapeHtml(item.coverImage)}" alt="${escapeHtml(item.name)}" />
      </div>
      <div class="modal-info">
        <span class="modal-cat">陶山文景 · ${escapeHtml(item.categoryLabel)}${item.skuCode ? " · " + escapeHtml(item.skuCode) : ""}</span>
        <h3 id="modalTitle">${escapeHtml(item.name)}</h3>
        <p class="modal-desc">${escapeHtml(item.details || item.summary || "")}</p>

        <div class="modal-specs">
          <div class="modal-spec-item">
            <span>规格 / 容量</span>
            <strong>${escapeHtml(item.capacity || "常规规格")}</strong>
          </div>
          <div class="modal-spec-item">
            <span>工艺说明</span>
            <strong>${escapeHtml(item.craftDesc || "宜兴原矿手作")}</strong>
          </div>
          <div class="modal-spec-item">
            <span>适茶 / 适用场景</span>
            <strong>${escapeHtml(item.teaPairing || "茶席品茗")}</strong>
          </div>
          <div class="modal-spec-item">
            <span>参考价格</span>
            <strong>${escapeHtml(item.priceText || "详询客服")}</strong>
          </div>
        </div>

        ${
          item.clayKey
            ? `
          <div class="modal-trace-box">
            <div>
              <span>上游原矿泥料溯源</span>
              <strong>宜兴市丁蜀镇利平源泥料厂 · ${escapeHtml(item.clayName || "")}</strong>
            </div>
            <button type="button" class="btn btn-outline btn-sm" data-trace-clay="${escapeHtml(item.clayKey)}">
              查看泥料档案 →
            </button>
          </div>
        `
            : ""
        }

        <div class="modal-actions">
          <button type="button" class="btn btn-primary btn-sm" data-inquire-vessel="${escapeHtml(item.name)}">
            咨询此款 / 预约实拍视频
          </button>
          <button type="button" class="btn btn-outline btn-sm" data-custom-vessel="${escapeHtml(item.name)}">
            以此款定制企业礼盒
          </button>
        </div>
      </div>
    </div>
  `;

  vesselModal.hidden = false;
  vesselModal.setAttribute("aria-hidden", "false");
  document.body.style.overflow = "hidden";
}

function closeVesselModal() {
  vesselModal.hidden = true;
  vesselModal.setAttribute("aria-hidden", "true");
  document.body.style.overflow = "";
}

/* ============================================================
   三通道联系表单切换
   ============================================================ */
function setInquiryChannel(channel, prefillMessage = "", claySelectName = "", sourceRef = "") {
  if (!CHANNEL_CONFIG[channel]) return;
  state.activeChannel = channel;
  state.sourceRef = sourceRef;

  document.querySelectorAll(".channel-btn").forEach((btn) => {
    btn.classList.toggle("active", btn.dataset.channel === channel);
  });

  const config = CHANNEL_CONFIG[channel];
  channelHint.innerHTML = config.hint;
  dynamicFields.innerHTML = config.fields;
  inquiryMessage.placeholder = config.placeholder;
  formSuccess.hidden = true;

  if (channel === "clay") {
    const claySelect = document.getElementById("claySelectField");
    if (claySelect) {
      state.clays.forEach((c) => {
        const opt = document.createElement("option");
        opt.value = c.name;
        opt.textContent = c.name;
        claySelect.appendChild(opt);
      });
      if (claySelectName) claySelect.value = claySelectName;
    }
  }
  if (prefillMessage) {
    inquiryMessage.value = prefillMessage;
  }
}

/* ============================================================
   事件绑定
   ============================================================ */
document.querySelectorAll(".tab-btn").forEach((btn) => {
  btn.addEventListener("click", () => {
    state.category = btn.dataset.category;
    document.querySelectorAll(".tab-btn").forEach((b) => b.classList.remove("active"));
    btn.classList.add("active");
    renderVessels();
  });
});

document.querySelectorAll("[data-jump-category]").forEach((card) => {
  card.addEventListener("click", () => {
    const cat = card.dataset.jumpCategory;
    state.category = cat;
    state.clayFilter = "all";
    document.querySelectorAll(".tab-btn").forEach((b) => {
      b.classList.toggle("active", b.dataset.category === cat);
    });
    document.querySelectorAll(".chip-btn").forEach((b) => {
      b.classList.toggle("active", b.dataset.clayFilter === "all");
    });
    renderVessels();
    document.getElementById("vessels").scrollIntoView({ behavior: "smooth" });
  });
});

vesselsGrid.addEventListener("click", (e) => {
  const card = e.target.closest(".vessel-card");
  if (card) openVesselModal(card.dataset.vesselId);
});

vesselsGrid.addEventListener("keydown", (e) => {
  if (e.key === "Enter" || e.key === " ") {
    const card = e.target.closest(".vessel-card");
    if (card) {
      e.preventDefault();
      openVesselModal(card.dataset.vesselId);
    }
  }
});

claySwatchGrid.addEventListener("click", (e) => {
  const btn = e.target.closest("[data-clay-select]");
  if (!btn) return;
  state.activeClayKey = btn.dataset.claySelect;
  state.activeTempIndex = 1;
  renderClaySwatches();
  renderClayDetail();
});

clayDetailPanel.addEventListener("click", (e) => {
  const tempBtn = e.target.closest("[data-temp-index]");
  if (tempBtn) {
    state.activeTempIndex = Number(tempBtn.dataset.tempIndex);
    renderClayDetail();
    return;
  }

  const openVesselBtn = e.target.closest("[data-open-vessel]");
  if (openVesselBtn) {
    openVesselModal(openVesselBtn.dataset.openVessel);
    return;
  }

  const reqClayBtn = e.target.closest("[data-request-clay]");
  if (reqClayBtn) {
    const clayName = reqClayBtn.dataset.requestClay;
    setInquiryChannel(
      "clay",
      `您好，我想咨询利平源「${clayName}」的泥料样本与价格，想了解现有目数与陈腐批次。`,
      clayName,
      clayName
    );
    document.getElementById("contact").scrollIntoView({ behavior: "smooth" });
  }
});

modalClose.addEventListener("click", closeVesselModal);
vesselModal.addEventListener("click", (e) => {
  if (e.target === vesselModal) {
    closeVesselModal();
    return;
  }

  const traceBtn = e.target.closest("[data-trace-clay]");
  if (traceBtn) {
    const clayKey = traceBtn.dataset.traceClay;
    closeVesselModal();
    state.activeClayKey = clayKey;
    state.activeTempIndex = 1;
    renderClaySwatches();
    renderClayDetail();
    document.getElementById("clay-archive").scrollIntoView({ behavior: "smooth" });
    return;
  }

  const inquireBtn = e.target.closest("[data-inquire-vessel]");
  if (inquireBtn) {
    const name = inquireBtn.dataset.inquireVessel;
    closeVesselModal();
    setInquiryChannel("retail", `您好，我对陶山文景「${name}」很感兴趣，方便发一下自然光实拍细节或出水视频吗？`, "", name);
    document.getElementById("contact").scrollIntoView({ behavior: "smooth" });
    return;
  }

  const customBtn = e.target.closest("[data-custom-vessel]");
  if (customBtn) {
    const name = customBtn.dataset.customVessel;
    closeVesselModal();
    setInquiryChannel("custom", `您好，想了解以「${name}」为基础的企业礼盒定制报价、起订量与刻字/印 LOGO 方案。`, "", name);
    document.getElementById("contact").scrollIntoView({ behavior: "smooth" });
  }
});

document.addEventListener("keydown", (e) => {
  if (e.key === "Escape" && !vesselModal.hidden) closeVesselModal();
});

document.querySelectorAll(".channel-btn").forEach((btn) => {
  btn.addEventListener("click", () => setInquiryChannel(btn.dataset.channel));
});

document.querySelectorAll("[data-inquiry-channel]").forEach((el) => {
  el.addEventListener("click", () => setInquiryChannel(el.dataset.inquiryChannel));
});

// 表单提交：优先入库 MySQL 8，离线时降级为原型演示反馈
inquiryForm.addEventListener("submit", async (e) => {
  e.preventDefault();
  const data = new FormData(inquiryForm);
  const payload = {
    channel: state.activeChannel,
    customerName: (data.get("name") || "").trim(),
    contactInfo: (data.get("phone") || "").trim(),
    interest: (data.get("interest") || "").trim(),
    preference: (data.get("preference") || "").trim(),
    sourceRef: state.sourceRef || "",
    message: (data.get("message") || "").trim()
  };

  const channelNames = {
    retail: "陶山文景零售选壶客服",
    custom: "陶山文景企业定制与商务团队",
    clay: "宜兴市丁蜀镇利平源泥料厂泥料专线"
  };

  if (state.backendOnline) {
    try {
      const resp = await fetch("/api/public/inquiries", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(payload)
      });
      const json = await resp.json();
      if (!resp.ok || json.code !== 0) {
        alert(json.message || "提交失败，请检查填写内容");
        return;
      }
      formSuccessText.textContent = `感谢 ${payload.customerName}！您的咨询已保存至「${channelNames[state.activeChannel]}」，工作人员将尽快通过 ${payload.contactInfo} 与您联系。`;
      formSuccess.hidden = false;
      inquiryForm.reset();
      state.sourceRef = "";
      return;
    } catch (err) {
      alert("网络请求失败，请稍后重试");
      return;
    }
  }

  formSuccessText.textContent = `感谢 ${payload.customerName}！当前为静态原型演示模式；启动 Spring Boot 后端后，您的留言将直接写入 MySQL 并在「${channelNames[state.activeChannel]}」后台可见。`;
  formSuccess.hidden = false;
  inquiryForm.reset();
});

// 移动端菜单切换
const mobileMenuBtn = document.getElementById("mobileMenuBtn");
const mobileNav = document.getElementById("mobileNav");

mobileMenuBtn.addEventListener("click", () => {
  const isHidden = mobileNav.hidden;
  mobileNav.hidden = !isHidden;
  mobileMenuBtn.setAttribute("aria-expanded", String(isHidden));
});

document.querySelectorAll(".mobile-nav-link").forEach((link) => {
  link.addEventListener("click", () => {
    mobileNav.hidden = true;
    mobileMenuBtn.setAttribute("aria-expanded", "false");
  });
});

// 滚动高亮当前导航项
const sections = document.querySelectorAll("main section[id]");
const navLinks = document.querySelectorAll(".main-nav .nav-link");

const observer = new IntersectionObserver(
  (entries) => {
    entries.forEach((entry) => {
      if (entry.isIntersecting) {
        const id = entry.target.getAttribute("id");
        navLinks.forEach((link) => {
          link.classList.toggle("active", link.getAttribute("href") === `#${id}`);
        });
      }
    });
  },
  { rootMargin: "-35% 0px -55% 0px" }
);

sections.forEach((sec) => observer.observe(sec));

// 启动初始化
loadBackendData();
