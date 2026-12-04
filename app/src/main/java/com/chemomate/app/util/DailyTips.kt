package com.chemomate.app.util

import java.util.Calendar

object DailyTips {
    private val tips = listOf(
        "Stay hydrated. Aim for 8-10 glasses of water daily, especially during treatment.",
        "Gentle walks can help reduce fatigue and improve mood during chemotherapy.",
        "Keep a food diary to track what helps with nausea and what makes it worse.",
        "Rest when your body tells you to. Recovery is not laziness, it's healing.",
        "Ginger tea or ginger candies can help ease chemotherapy-related nausea.",
        "Protein-rich foods help your body repair cells damaged during treatment.",
        "Practice deep breathing for 5 minutes daily to reduce anxiety and stress.",
        "Keep your hands and feet warm — cold sensitivity is common during chemo.",
        "Small, frequent meals are easier to manage than three large ones.",
        "Sunscreen is essential — many treatments increase skin sensitivity to sun.",
        "Talk to someone you trust about how you feel. You don't have to carry it alone.",
        "Frozen fruits can soothe mouth sores and provide nutrition at the same time.",
        "Light stretching or yoga can help manage joint stiffness from treatment.",
        "Write down questions before your doctor visits so you don't forget them.",
        "It's okay to say no. Protect your energy for what matters most to you.",
        "Coconut water is a natural source of electrolytes when you're dehydrated.",
        "Keep your living space clean to reduce infection risk during low immunity periods.",
        "Meditation apps can help you sleep better during treatment.",
        "Avoid raw or undercooked foods when your white blood cell count is low.",
        "Celebrate small victories — every completed treatment is a step forward.",
        "Moisturize your skin daily to combat dryness from treatment.",
        "Soft-bristled toothbrushes are gentler on sensitive gums during chemo.",
        "Listen to music or podcasts during treatment sessions to pass the time.",
        "Keep emergency numbers saved on your phone for quick access.",
        "Bland foods like rice, toast, and bananas are gentle on an upset stomach.",
        "Let your care team know about ANY side effects, no matter how small they seem.",
        "Laughter is medicine too. Watch something funny when you need a boost.",
        "Compression socks can help with swelling in your legs and feet.",
        "Take photos of any skin changes to show your doctor at the next visit.",
        "You are more than your diagnosis. Your story matters.",
        "Peppermint tea can help with digestive discomfort after treatment."
    )

    fun getTodaysTip(): String {
        val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        return tips[dayOfYear % tips.size]
    }
}
