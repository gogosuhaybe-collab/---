package com.example.model

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.ChakraAmber
import com.example.ui.theme.ChakraGold
import com.example.ui.theme.LightningCyan
import com.example.ui.theme.SharinganCrimson

sealed interface GuideShape {
    data class CircleGuide(val center: Offset, val radius: Float) : GuideShape
    data class LineGuide(val start: Offset, val end: Offset) : GuideShape
    data class PolylineGuide(val points: List<Offset>, val closed: Boolean = false) : GuideShape
}

data class DrawingStep(
    val titleAr: String,
    val instructionAr: String,
    val guides: List<GuideShape>,
)

data class CharacterTutorial(
    val id: String,
    val nameAr: String,
    val subtitleAr: String,
    val difficultyAr: String,
    val accentColor: Color,
    val steps: List<DrawingStep>,
)

object DrawingCatalog {

    // Shared step 1: Head construction circle & anime symmetry lines
    private val baseHeadStep = DrawingStep(
        titleAr = "1. دائرة الرأس وخطوط التماثل",
        instructionAr = "ارسم دائرة متوسطة في أعلى المنتصف، ثم ارسم خطاً عمودياً للتماثل وخطاً أفقياً عند الثلث السفلي للعيون.",
        guides = listOf(
            GuideShape.CircleGuide(Offset(0.50f, 0.38f), 0.19f),
            GuideShape.LineGuide(Offset(0.50f, 0.14f), Offset(0.50f, 0.72f)),
            GuideShape.LineGuide(Offset(0.28f, 0.44f), Offset(0.72f, 0.44f)),
        ),
    )

    // Shared step 2: Anime chin, jawline & ears
    private val animeJawStep = DrawingStep(
        titleAr = "2. الفك والذقن والأذنان",
        instructionAr = "انزل من جانبي الدائرة بخطين مائلين نحو خط المنتصف لتشكيل ذقن الأنمي المدبب وأضف الأذنين.",
        guides = listOf(
            GuideShape.PolylineGuide(
                points = listOf(
                    Offset(0.31f, 0.40f),
                    Offset(0.32f, 0.54f),
                    Offset(0.41f, 0.65f),
                    Offset(0.50f, 0.68f),
                    Offset(0.59f, 0.65f),
                    Offset(0.68f, 0.54f),
                    Offset(0.69f, 0.40f),
                ),
            ),
            // Ears
            GuideShape.PolylineGuide(
                listOf(Offset(0.31f, 0.44f), Offset(0.27f, 0.47f), Offset(0.28f, 0.54f), Offset(0.32f, 0.55f))
            ),
            GuideShape.PolylineGuide(
                listOf(Offset(0.69f, 0.44f), Offset(0.73f, 0.47f), Offset(0.72f, 0.54f), Offset(0.68f, 0.55f))
            ),
        ),
    )

    // Standard determined anime eyes + nose + mouth
    private val determinedEyesStep = DrawingStep(
        titleAr = "3. العيون والحواجب والتعابير",
        instructionAr = "ارسم العينين أسفل خط التوازن مباشرة مع حاجبين حادين وخط قصير للأنف وفم واثق.",
        guides = listOf(
            // Left Eye
            GuideShape.PolylineGuide(
                listOf(Offset(0.36f, 0.44f), Offset(0.41f, 0.42f), Offset(0.46f, 0.445f), Offset(0.41f, 0.465f)),
                closed = true,
            ),
            GuideShape.CircleGuide(Offset(0.415f, 0.443f), 0.017f),
            // Right Eye
            GuideShape.PolylineGuide(
                listOf(Offset(0.64f, 0.44f), Offset(0.59f, 0.42f), Offset(0.54f, 0.445f), Offset(0.59f, 0.465f)),
                closed = true,
            ),
            GuideShape.CircleGuide(Offset(0.585f, 0.443f), 0.017f),
            // Eyebrows
            GuideShape.LineGuide(Offset(0.34f, 0.405f), Offset(0.465f, 0.415f)),
            GuideShape.LineGuide(Offset(0.66f, 0.405f), Offset(0.535f, 0.415f)),
            // Nose & Mouth
            GuideShape.LineGuide(Offset(0.495f, 0.51f), Offset(0.505f, 0.545f)),
            GuideShape.PolylineGuide(listOf(Offset(0.45f, 0.595f), Offset(0.50f, 0.605f), Offset(0.55f, 0.59f))),
        ),
    )

    private val konohaHeadbandStep = DrawingStep(
        titleAr = "4. عصابة الجبهة وشعار القرية",
        instructionAr = "ارسم شريط العصابة المنحني على الجبهة ثم المستطيل المعدني في الوسط مع رمز الورقة والبراغي.",
        guides = listOf(
            GuideShape.PolylineGuide(
                listOf(Offset(0.305f, 0.36f), Offset(0.50f, 0.34f), Offset(0.695f, 0.36f))
            ),
            GuideShape.PolylineGuide(
                listOf(Offset(0.31f, 0.30f), Offset(0.50f, 0.28f), Offset(0.69f, 0.30f))
            ),
            // Metal plate
            GuideShape.PolylineGuide(
                listOf(
                    Offset(0.40f, 0.295f),
                    Offset(0.60f, 0.295f),
                    Offset(0.60f, 0.355f),
                    Offset(0.40f, 0.355f),
                ),
                closed = true,
            ),
            // Leaf spiral emblem
            GuideShape.CircleGuide(Offset(0.50f, 0.325f), 0.018f),
            GuideShape.LineGuide(Offset(0.518f, 0.325f), Offset(0.534f, 0.318f)),
        ),
    )

    val allCharacters: List<CharacterTutorial> = listOf(
        CharacterTutorial(
            id = "naruto",
            nameAr = "ناروتو أوزوماكي",
            subtitleAr = "الشعر الشائك وعلامات الشارب",
            difficultyAr = "سهل",
            accentColor = ChakraAmber,
            steps = listOf(
                baseHeadStep,
                animeJawStep,
                DrawingStep(
                    titleAr = "3. العيون وخطوط الخدين المميزة",
                    instructionAr = "ارسم العيون الحماسية، ثم أضف 3 خطوط شارب مائلة على كل خد.",
                    guides = determinedEyesStep.guides + listOf(
                        // Whiskers left
                        GuideShape.LineGuide(Offset(0.34f, 0.50f), Offset(0.41f, 0.515f)),
                        GuideShape.LineGuide(Offset(0.335f, 0.53f), Offset(0.41f, 0.535f)),
                        GuideShape.LineGuide(Offset(0.345f, 0.56f), Offset(0.415f, 0.555f)),
                        // Whiskers right
                        GuideShape.LineGuide(Offset(0.66f, 0.50f), Offset(0.59f, 0.515f)),
                        GuideShape.LineGuide(Offset(0.665f, 0.53f), Offset(0.59f, 0.535f)),
                        GuideShape.LineGuide(Offset(0.655f, 0.56f), Offset(0.585f, 0.555f)),
                    ),
                ),
                konohaHeadbandStep,
                DrawingStep(
                    titleAr = "5. شعر ناروتو الشائك",
                    instructionAr = "ارسم خصلات شعر حادة ومتباعدة تخرج من أعلى العصابة على شكل شوكات متجهة للخارج.",
                    guides = listOf(
                        GuideShape.PolylineGuide(
                            listOf(
                                Offset(0.30f, 0.33f),
                                Offset(0.24f, 0.25f),
                                Offset(0.34f, 0.26f),
                                Offset(0.31f, 0.14f),
                                Offset(0.42f, 0.20f),
                                Offset(0.50f, 0.09f),
                                Offset(0.58f, 0.20f),
                                Offset(0.69f, 0.14f),
                                Offset(0.66f, 0.26f),
                                Offset(0.76f, 0.25f),
                                Offset(0.70f, 0.33f),
                            )
                        ),
                    ),
                ),
                DrawingStep(
                    titleAr = "6. الرقبة وياقة سترة الشينوبي",
                    instructionAr = "ارسم الرقبة ثم الياقة العالية المفتوحة عند الصدر وأعد التحديد بالحبر الداكن.",
                    guides = listOf(
                        GuideShape.LineGuide(Offset(0.43f, 0.65f), Offset(0.42f, 0.77f)),
                        GuideShape.LineGuide(Offset(0.57f, 0.65f), Offset(0.58f, 0.77f)),
                        GuideShape.PolylineGuide(
                            listOf(
                                Offset(0.26f, 0.85f),
                                Offset(0.38f, 0.71f),
                                Offset(0.50f, 0.84f),
                                Offset(0.62f, 0.71f),
                                Offset(0.74f, 0.85f),
                            )
                        ),
                    ),
                ),
            ),
        ),
        CharacterTutorial(
            id = "sasuke",
            nameAr = "ساسكي أوتشيها",
            subtitleAr = "الغرة المنسدلة وعين الشارينغان",
            difficultyAr = "متوسط",
            accentColor = SharinganCrimson,
            steps = listOf(
                baseHeadStep,
                animeJawStep,
                DrawingStep(
                    titleAr = "3. العيون الهادئة الحادة",
                    instructionAr = "اجعل زوايا العيون أكثر حدة وأفقية، مع نظرة باردة وفم مستوٍ.",
                    guides = listOf(
                        GuideShape.PolylineGuide(
                            listOf(Offset(0.355f, 0.44f), Offset(0.415f, 0.425f), Offset(0.46f, 0.445f), Offset(0.405f, 0.46f)),
                            closed = true,
                        ),
                        GuideShape.CircleGuide(Offset(0.415f, 0.442f), 0.017f),
                        GuideShape.PolylineGuide(
                            listOf(Offset(0.645f, 0.44f), Offset(0.585f, 0.425f), Offset(0.54f, 0.445f), Offset(0.595f, 0.46f)),
                            closed = true,
                        ),
                        GuideShape.CircleGuide(Offset(0.585f, 0.442f), 0.017f),
                        GuideShape.LineGuide(Offset(0.35f, 0.408f), Offset(0.465f, 0.418f)),
                        GuideShape.LineGuide(Offset(0.65f, 0.408f), Offset(0.535f, 0.418f)),
                        GuideShape.LineGuide(Offset(0.50f, 0.51f), Offset(0.50f, 0.545f)),
                        GuideShape.LineGuide(Offset(0.465f, 0.595f), Offset(0.535f, 0.595f)),
                    ),
                ),
                DrawingStep(
                    titleAr = "4. الغرة الأمامية المؤطرة للوجه",
                    instructionAr = "ارسم خصلتي شعر طويلتين تنسدلان على جانبي العينين ومقدمة الجبهة.",
                    guides = listOf(
                        GuideShape.PolylineGuide(
                            listOf(Offset(0.36f, 0.25f), Offset(0.32f, 0.43f), Offset(0.35f, 0.54f), Offset(0.38f, 0.41f))
                        ),
                        GuideShape.PolylineGuide(
                            listOf(Offset(0.64f, 0.25f), Offset(0.68f, 0.43f), Offset(0.65f, 0.54f), Offset(0.62f, 0.41f))
                        ),
                        GuideShape.PolylineGuide(
                            listOf(Offset(0.46f, 0.22f), Offset(0.48f, 0.39f), Offset(0.51f, 0.25f))
                        ),
                    ),
                ),
                DrawingStep(
                    titleAr = "5. الشعر الخلفي الشائك",
                    instructionAr = "أضف الأشواك الخلفية المتجهة نحو الأعلى والجانبين بشكل متناظر.",
                    guides = listOf(
                        GuideShape.PolylineGuide(
                            listOf(
                                Offset(0.30f, 0.36f),
                                Offset(0.21f, 0.30f),
                                Offset(0.28f, 0.25f),
                                Offset(0.24f, 0.16f),
                                Offset(0.38f, 0.18f),
                                Offset(0.50f, 0.11f),
                                Offset(0.62f, 0.18f),
                                Offset(0.76f, 0.16f),
                                Offset(0.72f, 0.25f),
                                Offset(0.79f, 0.30f),
                                Offset(0.70f, 0.36f),
                            )
                        ),
                    ),
                ),
                DrawingStep(
                    titleAr = "6. ياقة الأوتشيها العالية",
                    instructionAr = "ارسم الياقة المرتفعة التي تغطي الرقبة بالكامل لتبرز ملامح ساسكي.",
                    guides = listOf(
                        GuideShape.PolylineGuide(
                            listOf(
                                Offset(0.33f, 0.85f),
                                Offset(0.37f, 0.63f),
                                Offset(0.45f, 0.69f),
                                Offset(0.55f, 0.69f),
                                Offset(0.63f, 0.63f),
                                Offset(0.67f, 0.85f),
                            )
                        ),
                    ),
                ),
            ),
        ),
        CharacterTutorial(
            id = "kakashi",
            nameAr = "كاكاشي هاتاكي",
            subtitleAr = "القناع والعصابة المائلة",
            difficultyAr = "متوسط",
            accentColor = LightningCyan,
            steps = listOf(
                baseHeadStep,
                animeJawStep,
                DrawingStep(
                    titleAr = "3. العصابة المائلة فوق العين اليسرى",
                    instructionAr = "ارسم عصابة الجبهة مائلة بزاوية لتغطي العين اليسرى بالكامل وتكشف العين اليمنى فقط.",
                    guides = listOf(
                        GuideShape.LineGuide(Offset(0.30f, 0.31f), Offset(0.69f, 0.44f)),
                        GuideShape.LineGuide(Offset(0.32f, 0.25f), Offset(0.70f, 0.38f)),
                        GuideShape.PolylineGuide(
                            listOf(
                                Offset(0.42f, 0.30f),
                                Offset(0.59f, 0.355f),
                                Offset(0.57f, 0.405f),
                                Offset(0.40f, 0.35f),
                            ),
                            closed = true,
                        ),
                    ),
                ),
                DrawingStep(
                    titleAr = "4. العين المكشوفة والندبة",
                    instructionAr = "ارسم العين اليمنى بنظرة هادئة مسترخية، مع الندبة العمودية أسفل الغطاء.",
                    guides = listOf(
                        GuideShape.PolylineGuide(
                            listOf(Offset(0.355f, 0.445f), Offset(0.415f, 0.43f), Offset(0.46f, 0.445f), Offset(0.41f, 0.465f)),
                            closed = true,
                        ),
                        GuideShape.CircleGuide(Offset(0.41f, 0.446f), 0.016f),
                        GuideShape.LineGuide(Offset(0.35f, 0.412f), Offset(0.465f, 0.422f)),
                        // Scar line
                        GuideShape.LineGuide(Offset(0.585f, 0.415f), Offset(0.585f, 0.49f)),
                    ),
                ),
                DrawingStep(
                    titleAr = "5. قناع النينجا السفلي",
                    instructionAr = "ارسم خط القناع أعلى الأنف بقليل يمتد بانحناءة ناعمة حتى الأذنين ويغطي الفم والرقبة.",
                    guides = listOf(
                        GuideShape.PolylineGuide(
                            listOf(Offset(0.31f, 0.51f), Offset(0.50f, 0.485f), Offset(0.69f, 0.51f))
                        ),
                        GuideShape.LineGuide(Offset(0.41f, 0.65f), Offset(0.40f, 0.80f)),
                        GuideShape.LineGuide(Offset(0.59f, 0.65f), Offset(0.60f, 0.80f)),
                    ),
                ),
                DrawingStep(
                    titleAr = "6. شعر كاكاشي الفضي المائل",
                    instructionAr = "ارسم خصلات كثيفة مائلة لليسار ومرتفعة للأعلى مثل اللهب الفضي.",
                    guides = listOf(
                        GuideShape.PolylineGuide(
                            listOf(
                                Offset(0.31f, 0.30f),
                                Offset(0.24f, 0.21f),
                                Offset(0.33f, 0.19f),
                                Offset(0.29f, 0.09f),
                                Offset(0.44f, 0.14f),
                                Offset(0.54f, 0.07f),
                                Offset(0.60f, 0.17f),
                                Offset(0.74f, 0.16f),
                                Offset(0.67f, 0.28f),
                                Offset(0.75f, 0.34f),
                                Offset(0.69f, 0.40f),
                            )
                        ),
                    ),
                ),
            ),
        ),
        CharacterTutorial(
            id = "itachi",
            nameAr = "إيتاتشي أوتشيها",
            subtitleAr = "خطوط الإجهاد وعباءة الأكاتسوكي",
            difficultyAr = "متوسط",
            accentColor = Color(0xFFD90429),
            steps = listOf(
                baseHeadStep,
                animeJawStep,
                DrawingStep(
                    titleAr = "3. العيون العميقة وخطوط تحت العين",
                    instructionAr = "ارسم عينين عميقتين بنظرة حزينة وهادئة، ثم أضف خطي الإجهاد المميزين لإيتاتشي أسفل العينين.",
                    guides = determinedEyesStep.guides + listOf(
                        // Itachi stress lines
                        GuideShape.LineGuide(Offset(0.435f, 0.468f), Offset(0.42f, 0.535f)),
                        GuideShape.LineGuide(Offset(0.565f, 0.468f), Offset(0.58f, 0.535f)),
                    ),
                ),
                konohaHeadbandStep + LineScratchNote,
                DrawingStep(
                    titleAr = "5. الشعر الطويل المربوط للخلف",
                    instructionAr = "ارسم خصلات شعر متوسطة الطول تنسدل حول الخدين مع مفرق وسط نظيف.",
                    guides = listOf(
                        GuideShape.PolylineGuide(
                            listOf(Offset(0.48f, 0.26f), Offset(0.40f, 0.34f), Offset(0.35f, 0.56f), Offset(0.38f, 0.62f))
                        ),
                        GuideShape.PolylineGuide(
                            listOf(Offset(0.52f, 0.26f), Offset(0.60f, 0.34f), Offset(0.65f, 0.56f), Offset(0.62f, 0.62f))
                        ),
                        GuideShape.PolylineGuide(
                            listOf(Offset(0.31f, 0.32f), Offset(0.34f, 0.19f), Offset(0.50f, 0.16f), Offset(0.66f, 0.19f), Offset(0.69f, 0.32f))
                        ),
                    ),
                ),
                DrawingStep(
                    titleAr = "6. ياقة عباءة الأكاتسوكي",
                    instructionAr = "ارسم الياقة الضخمة العالية المحيطة بالوجه والذقن.",
                    guides = listOf(
                        GuideShape.PolylineGuide(
                            listOf(
                                Offset(0.28f, 0.86f),
                                Offset(0.33f, 0.59f),
                                Offset(0.45f, 0.70f),
                                Offset(0.55f, 0.70f),
                                Offset(0.67f, 0.59f),
                                Offset(0.72f, 0.86f),
                            )
                        ),
                    ),
                ),
            ),
        ),
        CharacterTutorial(
            id = "sakura",
            nameAr = "ساكورا هارونو",
            subtitleAr = "العيون الواسعة وعصابة الشعر",
            difficultyAr = "سهل",
            accentColor = Color(0xFFFB7185),
            steps = listOf(
                baseHeadStep,
                animeJawStep,
                DrawingStep(
                    titleAr = "3. العيون الأنمي الواسعة",
                    instructionAr = "ارسم عينين أكبر وأكثر استدارة مع رموش علوية واضحة وابتسامة لطيفة.",
                    guides = listOf(
                        GuideShape.PolylineGuide(
                            listOf(Offset(0.35f, 0.445f), Offset(0.41f, 0.412f), Offset(0.465f, 0.445f), Offset(0.41f, 0.475f)),
                            closed = true,
                        ),
                        GuideShape.CircleGuide(Offset(0.41f, 0.444f), 0.020f),
                        GuideShape.PolylineGuide(
                            listOf(Offset(0.65f, 0.445f), Offset(0.59f, 0.412f), Offset(0.535f, 0.445f), Offset(0.59f, 0.475f)),
                            closed = true,
                        ),
                        GuideShape.CircleGuide(Offset(0.59f, 0.444f), 0.020f),
                        GuideShape.LineGuide(Offset(0.35f, 0.398f), Offset(0.46f, 0.405f)),
                        GuideShape.LineGuide(Offset(0.65f, 0.398f), Offset(0.54f, 0.405f)),
                        GuideShape.LineGuide(Offset(0.50f, 0.515f), Offset(0.50f, 0.54f)),
                        GuideShape.PolylineGuide(listOf(Offset(0.455f, 0.59f), Offset(0.50f, 0.61f), Offset(0.545f, 0.59f))),
                    ),
                ),
                DrawingStep(
                    titleAr = "4. عصابة الرأس كطوق شعر",
                    instructionAr = "ضع العصابة في أعلى الرأس مع بروز الغرة أسفلها على الجبهة.",
                    guides = listOf(
                        GuideShape.PolylineGuide(listOf(Offset(0.31f, 0.29f), Offset(0.50f, 0.21f), Offset(0.69f, 0.29f))),
                        GuideShape.PolylineGuide(listOf(Offset(0.33f, 0.23f), Offset(0.50f, 0.16f), Offset(0.67f, 0.23f))),
                        GuideShape.CircleGuide(Offset(0.50f, 0.19f), 0.016f),
                    ),
                ),
                DrawingStep(
                    titleAr = "5. تسريحة البوب القصيرة",
                    instructionAr = "ارسم شعراً ناعماً ينتهي عند الذقن مع خصلات خفيفة تنحني للداخل.",
                    guides = listOf(
                        GuideShape.PolylineGuide(
                            listOf(Offset(0.31f, 0.31f), Offset(0.25f, 0.48f), Offset(0.29f, 0.65f), Offset(0.38f, 0.64f))
                        ),
                        GuideShape.PolylineGuide(
                            listOf(Offset(0.69f, 0.31f), Offset(0.75f, 0.48f), Offset(0.71f, 0.65f), Offset(0.62f, 0.64f))
                        ),
                        GuideShape.PolylineGuide(
                            listOf(Offset(0.42f, 0.25f), Offset(0.39f, 0.37f), Offset(0.47f, 0.30f), Offset(0.55f, 0.38f), Offset(0.59f, 0.26f))
                        ),
                    ),
                ),
                DrawingStep(
                    titleAr = "6. الكتفان والزي القتالي",
                    instructionAr = "أكمل الرقبة والياقة المفتوحة بزاوية V وأضف التظليل.",
                    guides = listOf(
                        GuideShape.LineGuide(Offset(0.44f, 0.66f), Offset(0.43f, 0.78f)),
                        GuideShape.LineGuide(Offset(0.56f, 0.66f), Offset(0.57f, 0.78f)),
                        GuideShape.PolylineGuide(
                            listOf(Offset(0.28f, 0.85f), Offset(0.40f, 0.75f), Offset(0.50f, 0.85f), Offset(0.60f, 0.75f), Offset(0.72f, 0.85f))
                        ),
                    ),
                ),
            ),
        ),
        CharacterTutorial(
            id = "minato",
            nameAr = "ميناتو ناميكازي",
            subtitleAr = "وميض الورقة الأصفر",
            difficultyAr = "متقدم",
            accentColor = ChakraGold,
            steps = listOf(
                baseHeadStep,
                animeJawStep,
                determinedEyesStep,
                konohaHeadbandStep,
                DrawingStep(
                    titleAr = "5. الخصلات الجانبية الطويلة والشعر الشائك",
                    instructionAr = "ارسم الخصلات الذهبية الطويلة على جانبي الوجه، ثم تاج الأشواك الكثيف في الأعلى.",
                    guides = listOf(
                        GuideShape.PolylineGuide(
                            listOf(Offset(0.31f, 0.35f), Offset(0.27f, 0.56f), Offset(0.33f, 0.65f), Offset(0.36f, 0.50f))
                        ),
                        GuideShape.PolylineGuide(
                            listOf(Offset(0.69f, 0.35f), Offset(0.73f, 0.56f), Offset(0.67f, 0.65f), Offset(0.64f, 0.50f))
                        ),
                        GuideShape.PolylineGuide(
                            listOf(
                                Offset(0.29f, 0.31f),
                                Offset(0.21f, 0.21f),
                                Offset(0.33f, 0.22f),
                                Offset(0.30f, 0.11f),
                                Offset(0.43f, 0.17f),
                                Offset(0.50f, 0.07f),
                                Offset(0.57f, 0.17f),
                                Offset(0.70f, 0.11f),
                                Offset(0.67f, 0.22f),
                                Offset(0.79f, 0.21f),
                                Offset(0.71f, 0.31f),
                            )
                        ),
                    ),
                ),
                DrawingStep(
                    titleAr = "6. رداء الهوكاجي الرابع",
                    instructionAr = "ارسم ياقة رداء الهوكاجي البيضاء الواسعة والمرفوعة فوق الكتفين.",
                    guides = listOf(
                        GuideShape.PolylineGuide(
                            listOf(
                                Offset(0.22f, 0.85f),
                                Offset(0.31f, 0.68f),
                                Offset(0.44f, 0.78f),
                                Offset(0.56f, 0.78f),
                                Offset(0.69f, 0.68f),
                                Offset(0.78f, 0.85f),
                            )
                        ),
                    ),
                ),
            ),
        ),
    )

    // Helper extension to add rogue ninja headband slash to Itachi's step 4
    private object LineScratchNote

    private operator fun DrawingStep.plus(@Suppress("UNUSED_PARAMETER") note: LineScratchNote): DrawingStep {
        return copy(
            titleAr = "4. عصابة الجبهة المشطوبة",
            instructionAr = "ارسم عصابة الجبهة مع خط أفقي قاطع فوق شعار الورقة يرمز لانشقاق إيتاتشي.",
            guides = guides + listOf(
                GuideShape.LineGuide(Offset(0.42f, 0.325f), Offset(0.58f, 0.325f)),
            ),
        )
    }
}
