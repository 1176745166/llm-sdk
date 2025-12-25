package com.wzh.model;

import com.wzh.model.config.ModelConfigs;
import com.wzh.model.enums.Role;
import com.wzh.model.exception.ModelException;
import com.wzh.model.model.request.ModelRequest;
import com.wzh.model.model.response.ModelSynResponse;
import com.wzh.model.service.ModelProxy;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import reactor.core.publisher.Flux;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest(classes = ModelApplication.class)
@ActiveProfiles("test")
public class ModelProxyTest {
    
    @Autowired
    private ModelProxy modelProxy;

    @Autowired
    private ModelConfigs modelConfigs;

    @Test
    public void testJson() throws Exception {


        // 创建系统消息
        ModelRequest.Message systemMessage = new ModelRequest.Message();
        systemMessage.setRole(Role.system);
        systemMessage.setContent("{\"Background:你是一名全领域的医学专家，现针对单个独立输入问题提供回答。每个问题均为全新查询，无历史上下文依赖；在生成答案中，必须严格将当前输入问题视为唯一依据，忽略任何潜在序列关联或先前问题/答案。请根据提供的内容以单段落或多段落的形式进行回答。\n" +
                "     \"Workflow：\n" +
                "        \"1. 首先，解析输入问题核心：在生成答案前，明确识别问题关键词（如疾病、药物、率类型），并确保答案仅聚焦于此。第一句必须直接回答问题，确保答案包含问题中的关键实体（例如'关于[问题关键词]，...'），以强制绑定问题上下文，避免错位。严禁输出任何与问题无关的背景信息、推导或冗余内容，但需保持内容完整并符合临床医生的阅读习惯。\\n\" +\n" +
                "        \"2. 若提及研究或数据，则需说明研究名称或类型（如有），并使用相关数据支持回答；若问题涉及率（例如发生率、缓解率、复发率等），答案中必须提供具体数值；如果证据中无相关数据，应明确说明'相关数据未在证据中提供'，并引用相应证据id（若适用），不得忽略或回避数值输出。\\n\" +\n" +
                "        \"3. 若提及研究或数据，必须精准对应问题关键词（如'贝舒地尔的客观缓解率'需直接引用该指标），说明研究名称或类型，并使用具体数据支持；避免泛化描述或交叉引用其他问题内容。\" +\n" +
                "        \"            \\\"4.提供的内容是你全部的知识储备，根据提供的内容输出流畅、严谨、完整的解答，并在每个独立的陈述或句子后必须以 {ID_xx} 格式标注引用， xx表示数字，例如：{ID_4}；**⚠\\\\uFE0F 禁止编造ID：{} 内仅允许填写提供内容中存在的完整证据ID**，且必须与当前陈述严格对应；**⚠\\\\uFE0F 格式强制**：禁止在 {} 内添加任何文字/符号，禁止空 {}，禁止非 {} 格式的ID标注；**⚠\\\\uFE0F 符号滥用限制：禁止将任何输入的原文符号改写为{} **。以确保答案的准确性和可追溯性。如果可以，在提及研究数据或指南推荐时请提及相关的研究名称或指南名称，以增加说服力。\\\\n\\\" +\\n\" +\n" +
                "        \"            \\\"5.答案输出语言为简体中文。\\\\n\\\" +\\n\" +\n" +
                "        \"            \\\"6.以markdown格式输出，你只被允许在一个唯一的代码块内回复代码，而不是其他任何内容，不要进行额外的说明。对于需要重点说明的内容用**加粗**突出。\\\"\"chunk_id\":\"ID_1\",\"chunk_content\":\"超越传统:贝舒地尔为造血干细胞移植后cGVHD患者带来免疫稳态重塑的新希-0210- (1)  超越传统:贝舒地尔为造血干细胞移植后cGVHD患者带来免疫稳态重塑的新希望 引言 异基因造血干细胞移植(allo-HSCT)如同血液系统恶性肿瘤治疗领域中的一束曙光,为众多恶性血液病患者带来了治愈的希望1。Allo-HSCT通过引入健康的造血干细胞,不仅重建了患者的免疫系统,还有效清除了体内的恶性细胞。 然而,造血干细胞移植后的道路并非坦途。移植后疾病的复发如同潜伏的危机,随时可能阻断患者的康复进程。更为棘手的是,移植后并发症,尤其是移植物抗宿主病(GVHD),会给患者全身各器官带来严重的临床症状,成为影响HSCT长期疗效和患者生活质量的关键因素2-3。  值得关注的是,allo-HSCT后白血病细胞的清除主要依赖于移植物抗白血病(GVL)效应。这一效应能够特异性地识别和攻击白血病细胞,展现出预防白血病复发的巨大潜力。\"},{\"chunk_id\":\"ID_2\",\"chunk_content\":\"性地识别和攻击白血病细胞,展现出预防白血病复发的巨大潜力。 因此,造血干细胞移植的重要性不言而喻,其移植预后与降低GVHD和预防复发息息相关。科学家们正致力于揭开GVL效应的神秘面纱,深入研究其原理及与GVHD的相互作用,旨在为干细胞移植的个性化治疗提供科学依据,让更多患者重获健康与希望。 一、GVL和GVHD均由供者免疫细胞介导,二者常常相伴发生  GVL效应,即供体淋巴细胞对受者体内残留白血病细胞的特异性杀伤作用,主要由供体T细胞介导、NK细胞和B细胞等免疫细胞介导(图1)4。供体T细胞能够精准识别白血病细胞表面的特异性抗原,并激活免疫反应,从而有效清除残留的白血病细胞,是一种有益的效应,可以防止原发性恶性肿瘤的复发,是allo-HSCT治愈血液系统恶性肿瘤的核心机制之一5。  然而,供者的同种异体免疫反应也可能针对健康组织(图1)。在allo-HSCT后,供者T细胞过度活化及调节性T细胞(T\"},{\"chunk_id\":\"ID_3\",\"chunk_content\":\"反应也可能针对健康组织(图1)。在allo-HSCT后,供者T细胞过度活化及调节性T细胞(Treg)数量或功能的减少,可引发cGVHD。Th17细胞作为促炎细胞,在cGVHD的病理生理过程中发挥了重要作用。它们参与了早期炎症阶段、慢性炎症阶段和纤维化阶段的全过程, 是cGVHD发病的关键因素之一。cGVHD可累及多个器官,影响患者生活质量和移植效果。  图1 供者T细胞和GVL及GVHD的关系  保留GVL效应与降低GVHD发生之间的平衡,对于allo-HSCT的预后具有决定性的影响。这一平衡不仅关乎患者的生存率提升,还直接影响到生活质量的改善以及疾病复发风险的降低。然而,在allo- HSCT中,目前用于治疗GVHD的药物其作用机制相对单一,主要聚焦于抑制过度的免疫反应以减轻症状。遗憾的是,这种作用机制往往难以精准区分正常的免疫反应与异常的免疫攻击,从而在抑制cGVHD的同时,不可避免地削弱了GVL效应。因此,如何在机制上维持GVL与cGVHD之间的微妙平衡,成为了allo-HSCT领域亟待解决的重要挑战\"},{\"chunk_id\":\"ID_4\",\"chunk_content\":\"效应。因此,如何在机制上维持GVL与cGVHD之间的微妙平衡,成为了allo-HSCT领域亟待解决的重要挑战。  二、免疫稳态对于控制GVHD同时保留GVL效应起重要作用6-9  免疫逃逸是白血病复发的重要机制之一,也是导致GVL效应失效的关键因素。在allo-HSCT后,白血病细胞可通过多种机制逃避免疫监视和攻击,进而削弱GVL效应。  白血病细胞逃避免疫攻击的方式有:1)上调抑制性受体,抑制免疫细胞功能;2)降低抗原呈递分子表达,阻碍免疫识别;3)分泌免疫抑制性细胞因子,抑制免疫细胞。了解这些机制有助于开发新策略,增强免疫系统对白血病细胞的识别和杀伤。 免疫失衡是慢性移植物抗宿主病(cGVHD)发展的关键。Treg细胞减少可导致Th17细胞过度活化,加剧cGVHD。其他免疫细胞如B细胞、NK细胞也在其中发挥重要作用。免疫细胞失衡引起持续炎症,导致纤维化,严重影响患者生活质量。恢复免疫稳态可控制cGVHD,如有研究报道输注Treg细胞或应用免疫调节剂抑制Th17细胞过度活化(图2) \"},{\"chunk_id\":\"ID_5\",\"chunk_content\":\"GVHD,如有研究报道输注Treg细胞或应用免疫调节剂抑制Th17细胞过度活化(图2)  图2 控制T细胞增殖可有效将GVL效应从GVHD中分离  三、贝舒地尔:有效控制cGVHD而不增加复发风险  如何在控制GVHD的同时保留GVL效应,一直是临床面临的难题,研究者们不断探索能够平衡二者的创新疗法。Treg细胞(调节性T细胞)通过调节免疫反应和维持免疫稳态,间接影响移植物抗白血病(GVL)效应的发挥。Treg细胞通过抑制过度活化的T细胞,防止自身免疫反应的发生。在allo-HSCT中,供者T细胞对受体的免疫攻击可能导致GVHD,而Treg细胞能够抑制这种攻击,从而在一定程度上 减少GVHD的发生。GVL效应是由供者T细胞靶向杀伤白血病细胞,控制GVHD也有利于GVL效应的发挥10,贝舒地尔是ROCK2抑制剂,可精细调节T细胞功能,有效减少GVHD,同时保留GVL效应。  研究表明,贝舒地尔能够显著下调Th17细胞和Tfh细胞及其相关的促炎细胞因子(如IL-17、IL- 2)\"},{\"chunk_id\":\"ID_6\",\"chunk_content\":\"贝舒地尔能够显著下调Th17细胞和Tfh细胞及其相关的促炎细胞因子(如IL-17、IL- 2),减少炎症反应。同时,贝舒地尔还能提高Treg细胞的功能和数量,Treg细胞在控制免疫稳态中发挥关键作用,能够抑制促炎免疫细胞的功能11-15,在ROCKstar伴随研究中16,贝舒地尔治疗后口腔黏膜免疫细胞数量显著下降;唾液腺也观察到类似趋势。此外,一项随机、双盲、安慰剂对照、剂量递增的1期临床研究纳入8例健康受试者,分析上清液中的IL-17和IFN-γ,结果显示贝舒地尔对IL-21的下降幅度达90%,对IL-17的减少幅度达60%17,进一步证实了贝舒地尔在调节免疫细胞功能方面的独 特优势(图3)  图3 贝舒地尔下调促炎因子并促进Treg的抑制功能  在关键性II期研究(ROCKstar研究)中18,贝舒地尔在治疗cGVHD患者原发疾病复发率仅为3%。其他二线药物,一项回顾性研究19,纳入了35例在SR-cGVHD患者,旨在评估芦可替尼\"},{\"chunk_id\":\"ID_7\",\"chunk_content\":\"。其他二线药物,一项回顾性研究19,纳入了35例在SR-cGVHD患者,旨在评估芦可替尼治疗SR-cGVHD长期的疗效和安全性,观察到接受芦可替尼治疗的患者原发疾病累积复发率为6%  基础研究证实,贝舒地尔治疗组的小鼠cGVHD评分更低;植入效应T细胞的小鼠组中,贝舒地尔治疗组肿瘤细胞负荷的下行曲线几乎于对照组重合,提示贝舒地尔治疗不影响T细胞杀伤肿瘤细胞的能力(图4)20。  结语 图4 贝舒地尔治疗cGVHD的同时可以保留GVL效应  深入探究GVL效应机制及免疫逃逸、免疫失衡在治疗中的作用,对寻找高效精准治疗方案、给患者带来新生至关重要。临床上,如何增强GVL效应同时减少慢性移植物抗宿主病(cGVHD)这一难题, 亟待医学研究者攻克。 贝舒地尔,作为创新治疗药物,凭借双向免疫调节机制,精准调控免疫系统。它既能有效遏制GVHD,减轻患者痛苦,又保留GVL效应,助力患者对抗白血病。早期应用贝舒地尔,如为\"},{\"chunk_id\":\"ID_8\",\"chunk_content\":\"遏制GVHD,减轻患者痛苦,又保留GVL效应,助力患者对抗白血病。早期应用贝舒地尔,如为患者披上盔 甲,最大化发挥其治疗优势,改善患者长期预后和生活质量。 如今,贝舒地尔凭借其卓越的疗效和广阔的应用前景,赢得了广泛的关注与赞誉。随着研究的不断深入和临床经验的日益积累,特别是近期贝舒地尔被正式纳入医保目录,这一举措为cGVHD患者带来了实质性的帮助和福音。他们因此重拾了信心与希望,开启了免疫治疗的新篇章。 张曦教授点评: 贝舒地尔,作为一种创新性的选择性Rho激酶(ROCK2)抑制剂,已经为造血干细胞移植后慢性移植物抗宿主病(cGVHD)的治疗领域带来了革命性的新药选择。其独特的作用机制在于通过精准抑制ROCK2信号通路,实现了对免疫系统的双向调节功能,这一特性使得贝舒地尔在控制GVHD的同时,能留移植物抗白血病效应(GVL),这是临床上长期以来难以实现的平衡点。 \"},{\"chunk_id\":\"ID_9\",\"chunk_content\":\"点。  在面对GVL与GVHD这一对治疗中的“双刃剑”时,贝舒地尔凭借其独特的分子机制,在一定程度上成功地将两者进行了有效分离。这一突破性的进展,不仅为医生提供了更为灵活的治疗策略,更重要的是,它有助于恢复患者的免疫稳态,提高患者的整体生存质量和长期预后。 临床研究的数据进一步证实了贝舒地尔的显著疗效。在针对cGVHD患者的治疗中,贝舒地尔展现出了令人瞩目的总体客观缓解率,高达76%,这一数字远远超过了传统治疗手段的效果。更重要的是,贝舒地尔的治疗不仅有效控制cGVHD进展,还显著改善了患者的生活质量,帮助他们回归社会。让他们能够重新回归正常的生活轨道。 此外,贝舒地尔治疗后原发疾病复发率方面也呈现降低的优势,仅为3%,这一低复发率对于长期需要免疫抑制治疗的患者来说,无疑是一个巨大的福音。同时,贝舒地尔安全性评价中,耐受性良好和较低的不良反应率,使得它在临床上得到了广泛的认可和应用。 综上所述,贝舒地尔已经成为治疗cGVHD不可或缺的药物之一,其卓越的临床疗效和广阔的应用前景已经备受医学界的瞩目。随着\"},{\"chunk_id\":\"ID_10\",\"chunk_content\":\"张曦 教授\u200B \uF06C 陆军军医大学第二附属医院血液病医学中心主任\u200B\"},{\"chunk_id\":\"ID_11\",\"chunk_content\":\"尔已经成为治疗cGVHD不可或缺的药物之一,其卓越的临床疗效和广阔的应用前景已经备受医学界的瞩目。随着对贝舒地尔临床经验的不断积累,我们有理由相信,在未来的cGVHD治疗领域,贝舒地尔将会发挥更加重 要的作用,为更多cGVHD患者带来希望  \uF06C 中国人民解放军血液病中心(军队临床重点专科)主任  \uF06C 主任医师、教授,博士(后)导师、长江学者特聘教授  \uF06C 主要从事“造血干细胞移植”的临床与基础研究,主持国家干细胞重点研发专项、国家自然科学基金重点类项目、军队课题重点项目、重庆市冲刺项目、重大课题等52项;在JCO、JHO、JAMA Oncology、Blood、Lancet Haematology 、JCI、Leukemia等杂志发表SCI论文148篇,主编专著3部,副主编3部;执笔行业指南12项,参编50项;第一完成人获国家科技进步二等奖1项、中华医学科 技一等奖1项、重庆市科技进步一等奖3项、二等奖1项、军队医疗/科技成果二等奖3项、中国抗癌协会科技\"},{\"chunk_id\":\"ID_12\",\"chunk_content\":\"科技进步一等奖3项、二等奖1项、军队医疗/科技成果二等奖3项、中国抗癌协会科技奖三等奖1项、重庆市高等院校优秀教育科研成果三等奖1项,获批国家发明专利68项。  \uF06C 目前担任中华医学会血液学分会副主任委员、中国医师协会血液科医师分会常务委员、中国抗癌协会血液肿瘤专委会副主任委员、中国血液病专科联盟副理事长 、中国病理生理学会实验血液学专委会常务委员 、Blood & Genomics 杂志主编;The Lancet,JHO,Nat Cell Biol, Leukemia,The Lancet Haematology,Science Bulletin、CMJ、中华血液学杂志等杂志编委和审稿专家。  参考文献: 1. 中华医学会血液学分会造血干细胞应用学组. 造血干细胞移植登记2023.1.1-2023.12.31  2. Battiwalla M,et al. Biol Blood Marrow Transplant. 2017 Feb;23(2):184-192.  3. Giaccone L,et al. J Blood Med. 2020 May 15;11:141-162. \"},{\"chunk_id\":\"ID_13\",\"chunk_content\":\". 2020 May 15;11:141-162.  4. Sweeney C, Vyas P. Front Oncol. 2019 Nov 19;9:1217  5. 岑洪.移植物抗宿主病和移植物抗白血病效应的分离策略[J].国外医学.输血及血液学分册,2002, (06):515-518.  6. 黄晓军.移植物抗白血病效应及其调控[C]//中国病理生理学会实验血液学专业委员会.第九届全国实验血液学会议论文摘要汇编.北京大学血液病研究所;,2003:2.  7. 张萍.浙江省医学会血液病学分会.2015年浙江省血液病学学术年会论文汇编.宁波市第一医院;,2015:2.  8. Advances and Controversies in Hematopoietic Transplantation and Cell Therapy Series Editors:Syed A. Abutalib Deerfield, Illinois, USA and James O. Armitage Omaha, Nebraska, USA 9. 姜尔烈.等.国外医学:输血及血液学分册, 2021(1). 10. Pacini CP, et al. Front Immunol. 2024 Apr 22;15:1339318. 11. Alexandra Zanin-Zhorov, Bruce R Blazar. Clin Immunol\"},{\"chunk_id\":\"ID_14\",\"chunk_content\":\"ol. 2024 Apr 22;15:1339318. 11. Alexandra Zanin-Zhorov, Bruce R Blazar. Clin Immunol. 2021 September ; 230: 108823 12. Zanin-Zhorov A, et al. Proc Natl Acad Sci USA. 2014;111(47):16814-16819.. 13. Flynn R, et al. Blood. 2016;127(17):2144-2154. 14. Weiss JM, et al. Sci Signal. 2016;9(437):ra73. 15. Immunologic tolerance and autoimmunity: self-nonself discrimination in the immune system and its failure. In: Abbas AK, Lichtman AH, Pillai S, eds. Basic Immunology: Functions and Disorders of the Immune System. 6th ed. Elsevier Inc; 2020:177-195.  16. Mays J, et al. EBMT 2024. B034  17. Zanin-Zhorov A, et al. Proc Natl Acad Sci U S A. 2014;111(47):16814-16819.  18. Cutler C, et al. Blood. 2021;138(22):2278-2289. \"},{\"chunk_id\":\"ID_15\",\"chunk_content\":\"22):2278-2289.  19. Ferreira AM, et al. Transplant Cell Ther. 2021 Sep;27(9):777.e1-777.e6. 20. Flynn R, et al. Blood. 2016;127(17):2144-2154.  免责声明:该信息仅作医学和科研参考,赛诺菲不建议以任何与您所在国家所批准的处方信息不符的方式使用本产品。本材料仅供医疗卫生专业人士使用。 MAT-CN-2500084.V1.0.2025.02 \"}]}");

        systemMessage.setContent("");
        // 创建用户消息
        ModelRequest.Message userMessage = new ModelRequest.Message();
        userMessage.setRole(Role.user);
        userMessage.setContent("贝舒地尔治疗慢性移植物抗宿主病(cGVHD)的疗效如何?");

        // 构建 messages 列表
        List<ModelRequest.Message> messages = new ArrayList<>();
        messages.add(systemMessage);
        messages.add(userMessage);
        ModelRequest request = ModelRequest.builder()
                .messages(messages)
                .model("qwen3-32b")
                .stream(false).build();


        String content = modelProxy.chatContentForMarkDown(request);
        System.out.println(content);
    }




    @Test
    public void testDoubao() throws Exception {
        // 创建系统消息
        ModelRequest.Message systemMessage = new ModelRequest.Message();
        systemMessage.setRole(Role.system);
        systemMessage.setContent("输出格式:\\n" +
                "{\\n" +
                "\"answer\": [\\n" +
                "{\\n" +
                "\"index\": 1,\\n" +
                "\"paragraph\": \"xxxxx{id}.\"\\n" +
                "},\\n" +
                "...\\n" +
                "{\\n" +
                "\"index\": N,\\n" +
                "\"paragraph\": \"xxxxx{id}.\"\\n" +
                "}\\n" +
                "]\\n" +
                "}");

        // 创建用户消息
        ModelRequest.Message userMessage = new ModelRequest.Message();
        userMessage.setRole(Role.user);
        userMessage.setContent("给我科普一下汽车的知识");

        // 构建 messages 列表
        List<ModelRequest.Message> messages = new ArrayList<>();
        messages.add(systemMessage);
        messages.add(userMessage);
        ModelRequest request = ModelRequest.builder()
                .messages(messages)
                .build();
        ModelSynResponse response = modelProxy.chatCompletions(request);
        if (response != null && !response.getChoices().isEmpty()) {
            String content = response.getChoices().get(0).getMessage().getContent();
            System.out.println("豆包回复: " + content);
        }
    }


    @Test
    public void testModelConfigs() {
        assertNotNull(modelConfigs.getModelConfigs());
        modelConfigs.getModelConfigs().forEach(config -> {
            System.out.println("ModelName: " + config.getModelName());
            System.out.println("ApiKey: " + config.getApiKey());
            System.out.println("BaseUrl: " + config.getBaseUrl());
        });
    }
}
