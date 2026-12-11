package com.projectzora.assistant.agent

interface Planner {

    suspend fun createPlan(

        userInput: String

    ): AgentPlan

}