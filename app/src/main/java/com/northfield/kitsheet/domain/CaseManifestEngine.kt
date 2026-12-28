package com.northfield.kitsheet.domain

object CaseManifestEngine {

    fun buildCaseTree(
        cases: List<PelicanCase>,
        items: List<GearItem>,
    ): List<CaseTreeNode> {
        val sortedCases = cases.sortedWith(compareBy<PelicanCase> { it.sortOrder }.thenBy { it.name })
        val caseIds = sortedCases.map { it.id }.toSet()
        val itemsByCase = items.groupBy { it.caseId }
        val childrenByParent = sortedCases.groupBy { parent ->
            val pId = parent.parentCaseId
            if (pId != null && pId in caseIds && pId != parent.id) pId else null
        }

        val roots = childrenByParent[null].orEmpty()
        val visited = mutableSetOf<String>()
        return roots.mapNotNull { root ->
            buildNode(root, depth = 0, childrenByParent, itemsByCase, visited)
        }
    }

    private fun buildNode(
        pelicanCase: PelicanCase,
        depth: Int,
        childrenByParent: Map<String?, List<PelicanCase>>,
        itemsByCase: Map<String, List<GearItem>>,
        visited: MutableSet<String>,
    ): CaseTreeNode? {
        if (!visited.add(pelicanCase.id) || depth > 8) return null
        val directItems = itemsByCase[pelicanCase.id].orEmpty().sortedBy { it.name }
        val childNodes = childrenByParent[pelicanCase.id].orEmpty().mapNotNull { child ->
            buildNode(child, depth + 1, childrenByParent, itemsByCase, visited)
        }

        val directWeight = directItems.sumOf { it.weightLbs }
        val directValue = directItems.sumOf { it.replacementValueUsd }
        val directSubCost = directItems.filter { !it.isOwned }.sumOf { it.subRentalDailyCostUsd }
        val directSubBill = directItems.filter { !it.isOwned }.sumOf { it.subRentalBillingUsd }
        val directLoadIn = directItems.count { it.loadInVerified }
        val directWrapOut = directItems.count { it.wrapOutVerified }
        val directMissingAtWrap = directItems.count { it.loadInVerified && !it.wrapOutVerified }

        val totalWeight = pelicanCase.emptyCaseWeightLbs + directWeight + childNodes.sumOf { it.cumulativeWeightLbs }
        val totalValue = directValue + childNodes.sumOf { it.cumulativeReplacementValueUsd }
        val totalSubCost = directSubCost + childNodes.sumOf { it.cumulativeSubRentalCostUsd }
        val totalSubBill = directSubBill + childNodes.sumOf { it.cumulativeSubRentalBillingUsd }
        val totalItems = directItems.size + childNodes.sumOf { it.totalItemCount }
        val totalLoadIn = directLoadIn + childNodes.sumOf { it.loadInVerifiedCount }
        val totalWrapOut = directWrapOut + childNodes.sumOf { it.wrapOutVerifiedCount }
        val totalMissing = directMissingAtWrap + childNodes.sumOf { it.missingAtWrapCount }

        return CaseTreeNode(
            pelicanCase = pelicanCase,
            depth = depth,
            directItems = directItems,
            children = childNodes,
            cumulativeWeightLbs = ProductionDayRateEngine.roundCents(totalWeight),
            cumulativeReplacementValueUsd = ProductionDayRateEngine.roundCents(totalValue),
            cumulativeSubRentalCostUsd = ProductionDayRateEngine.roundCents(totalSubCost),
            cumulativeSubRentalBillingUsd = ProductionDayRateEngine.roundCents(totalSubBill),
            totalItemCount = totalItems,
            loadInVerifiedCount = totalLoadIn,
            wrapOutVerifiedCount = totalWrapOut,
            missingAtWrapCount = totalMissing,
        )
    }

    fun computeTelemetry(
        cases: List<PelicanCase>,
        items: List<GearItem>,
        isWrapCheckMode: Boolean,
    ): CaseTelemetry {
        val totalWeight = cases.sumOf { it.emptyCaseWeightLbs } + items.sumOf { it.weightLbs }
        val totalValue = items.sumOf { it.replacementValueUsd }
        val ownedValue = items.filter { it.isOwned }.sumOf { it.replacementValueUsd }
        val subCost = items.filter { !it.isOwned }.sumOf { it.subRentalDailyCostUsd }
        val subBilling = items.filter { !it.isOwned }.sumOf { it.subRentalBillingUsd }
        val loadInVerified = items.count { it.loadInVerified }
        val wrapOutVerified = items.count { it.wrapOutVerified }
        val missingAtWrap = items.count { !it.wrapOutVerified }
        val redlineActive = isWrapCheckMode && items.isNotEmpty() && missingAtWrap > 0

        return CaseTelemetry(
            totalCases = cases.size,
            totalItems = items.size,
            totalWeightLbs = ProductionDayRateEngine.roundCents(totalWeight),
            totalReplacementValueUsd = ProductionDayRateEngine.roundCents(totalValue),
            ownedGearValueUsd = ProductionDayRateEngine.roundCents(ownedValue),
            totalSubRentalCostUsd = ProductionDayRateEngine.roundCents(subCost),
            totalSubRentalBillingUsd = ProductionDayRateEngine.roundCents(subBilling),
            subRentalMarginUsd = ProductionDayRateEngine.roundCents(subBilling - subCost),
            loadInVerifiedCount = loadInVerified,
            wrapOutVerifiedCount = wrapOutVerified,
            missingAtWrapCount = missingAtWrap,
            isWrapRedlineActive = redlineActive,
        )
    }
}
