package com.projectzora.assistant.agent

import com.projectzora.assistant.models.ResponseMode

data class AgentPlan(

    val goal: Goal,

    val steps: List<PlanStep>,

    val responseMode: ResponseMode

)