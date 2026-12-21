/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

package com.mgmtp.a12.workflows.engine.internal.delegates.api

/**
 * Defines the valid values for delegate expressions in BPMN models, e.g., #{sendEmailDelegate}. These are public API.
 *
 * The advantage over "Java Class" service task is that the bean names decouples from the package and class name.
 */
object DelegateBeanNames {
    const val SEND_EMAIL_DELEGATE = "sendEmailDelegate"
    const val CREATE_DOCUMENT_DELEGATE = "createDocumentDelegate"
    const val CREATE_LINK_DELEGATE = "createRelationshipLinkDelegate"
    const val DELETE_LINK_DELEGATE = "deleteRelationshipLinkDelegate"
    const val RELINK_DOCUMENT_DELEGATE = "relinkDocumentDelegate"
    const val SET_STATUS_DELEGATE = "setStatusDelegate"
    const val SYNC_AVAILABLE_FIELDS_DELEGATE = "syncAvailableFieldsDelegate"
}
