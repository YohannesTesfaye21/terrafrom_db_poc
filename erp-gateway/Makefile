.PHONY: run stop

JAVA_HOME ?= $(shell /usr/libexec/java_home -v 17)
REPO_ROOT := $(abspath $(dir $(lastword $(MAKEFILE_LIST))))
export TERRAFORM_ROOT := $(abspath $(REPO_ROOT)/../terrafrom_dv)
export TERRAFORM_ENV_DIR := $(TERRAFORM_ROOT)/terraform/dev
export TERRAFORM_TENANTS_JSON := $(TERRAFORM_ENV_DIR)/tenants.auto.tfvars.json

run: stop
	export JAVA_HOME=$(JAVA_HOME) && mvn spring-boot:run

stop:
	@for pid in $$(lsof -t -iTCP:18081 -sTCP:LISTEN 2>/dev/null); do kill $$pid 2>/dev/null || true; done
