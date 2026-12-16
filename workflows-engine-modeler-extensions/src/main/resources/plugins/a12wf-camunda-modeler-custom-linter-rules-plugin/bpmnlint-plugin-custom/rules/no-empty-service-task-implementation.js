/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

const {
  is
} = require('bpmnlint-utils');


/**
 * Rule that reports service tasks with empty topic or delegate expression
 */
module.exports = function() {

  function check(node, reporter) {
    if (is(node, 'bpmn:ServiceTask')) {

      if((node.type === 'external' && node.topic === '')) {
        reporter.report(node.id, 'Service Task implementation is missing topic');
      } else if(node.delegateExpression === '') {
        reporter.report(node.id, 'Service Task implementation is missing delegate expression');
      }
    }
  }

  return {
    check: check
  };
};
