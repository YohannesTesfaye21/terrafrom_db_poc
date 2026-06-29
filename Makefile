.PHONY: up down init plan apply output check test run stop

up down init plan apply output check:
	$(MAKE) -C terrafrom_dv $@

test run stop:
	$(MAKE) -C erp-gateway $@
