/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

const {
  is
} = require('bpmnlint-utils');


/**
 * Rule that reports service tasks with delegate expression not matching expression pattern
 */
module.exports = function() {

  function check(node, reporter) {
    if (is(node, 'bpmn:ServiceTask')) {

      let expressionPattern = /^\${.*}$/
      let expressionPatternOld = /^#{.*}$/

      if(node.delegateExpression) {

       if(!expressionPattern.test(node.delegateExpression) && !expressionPatternOld.test(node.delegateExpression)) {
          reporter.report(node.id, 'Delegate expression for ServiceTask should be of type ${myDelegateExpression}');
        }
      }
    }
  }

  return {
    check: check
  };
};
