/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 * Copyright (c) 2012-2027 mgm technology partners GmbH
 * See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com
 */

const {
  is
} = require('bpmnlint-utils');


/**
 * Rule that reports user tasks which do not have a form key defined
 */
module.exports = function() {

  function check(node, reporter) {
    if (is(node, 'bpmn:UserTask')) {

      if(!node.formKey) {
        reporter.report(node.id, 'User tasks should define a form key for external task forms');
      }
    }
  }

  return {
    check: check
  };
};
