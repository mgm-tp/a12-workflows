/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

const {
  is
} = require('bpmnlint-utils');


/**
 * Rule that reports service tasks not using external or delegate implementation
 */
module.exports = function() {

  function check(node, reporter) {
    if (is(node, 'bpmn:ServiceTask')) {

      if(node.type !== 'external' && node.delegateExpression === undefined) {

        reporter.report(node.id, 'Service Task should only use external or delegate expression');

      }
    }
  }

  return {
    check: check
  };
};
