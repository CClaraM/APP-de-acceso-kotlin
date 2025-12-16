package com.dcl.accessapp.ui.enrollment.components

class HybridFingerFlow {

    fun beginCapture() {
        // TODO: enviar comando AS608 continuously
    }

    fun captureFirst(template: String) = template

    fun captureSecond(template: String) = template

    fun mergeTemplates(t1: String, t2: String): String {
        // hardware merges, but here we return final template
        return t2
    }
}