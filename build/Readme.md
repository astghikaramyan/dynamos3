This folder contains all the artifacts necessary to build/tag/deploy your application image as well as Helm 3 files necessary to deploy your application to an EKS cluster

Assumptions:

1. You have an EKS cluster setup in the region you need your application deployed
2. You have aws cli (configured with credentials), kubectl, Docker and Helm 3 commands available
3. You have the values necessary for your application abstracted into <env>-<region>.yaml file 

In order to deploy an application, you must first make an app image available in a given repository. In our case, it is ECR (ECR repositories are region specific. However, an app image in 1 region per a given aws account is generally sufficient). Below are the instructions to build / tag and push an image to an ECR. 

** Retrieve an authentication token and authenticate your Docker client to your registry **

```
aws ecr get-login-password --region <region name> | docker login --username AWS --password-stdin <registry url>
```
example:

```
aws ecr get-login-password --region us-east-1 | docker login --username AWS --password-stdin 771964302238.dkr.ecr.us-east-1.amazonaws.com
```

** Build your Docker image using the following command, from the current directory ** 

```
docker build -t <application name> .
```
example:

```
docker build -t ows-spring-boot .
```

** After the build completes, tag your image so you can push the image to this repository: **

```
docker tag <the tag that was built locally from previous command> <registry url>/<the tag that was built locally from previous command>
```

example

```
docker tag ows-spring-boot:latest 771964302238.dkr.ecr.us-east-1.amazonaws.com/ows-spring-boot:latest
```

** Run the following command to push this image to your newly created AWS repository **

```
docker push <the fully qualified tag name from above including registry url and tag name>
```

example

```
docker push 771964302238.dkr.ecr.us-east-1.amazonaws.com/ows-spring-boot:latest
```

** NOTE **  

Make sure the newly pushed tag is referenced appropriately in the <env>-<region>.yaml file. This is where k8s pulls the image for your application that is being deployed next.

** Deploying your application **  

Application can be deployed using the following command:


** IMPORTANT NOTE **

Before you attempt to deploy your application, please make sure the following factors are considered

* Make sure your credentials are setup against the correct environment and eks cluster within it
* Make sure your override files (commmon.yaml and one or more env-region.yaml files have all the necessary overrides. For example, The default chart is designed to fail at startup unless you pay attention to the cpu and memory requirements and override them carefully to suit your applications' needs. The common helm chart can be found @ http://sdlcscm.hiw.com/projects/BCIA/repos/helm-3-charts/browse/deploy-k8s-app

Syntax:

```
 helm install [NAME] [CHART] [flags]  Refer to https://helm.sh/docs/helm/helm_install/ for more details

NAME: Name of the application
CHART: Path to a specific version of your chart including the chart tgz file name
FLAGS: One or more -f or --set flags 
```


Example: 

```
helm upgrade ows-spring-boot /Users/manchid/projects/ihg/bcia/helm-3-charts/deploy-k8s-app/ihg-deploy-k8s-app-1.0.0.tgz -f commonValues.yaml -f dev-us-east-1.yaml --install --debug
```
For information on how to package a helm chart, please refer to the following link:

```
http://sdlcscm.hiw.com/projects/BCIA/repos/helm-3-charts/browse/deploy-k8s-app/README.md
```

** NOTE **

1. One or more values files need to be passed into the helm upgrade command to upgrade or install an application
2. The values in the last file (right most) gets the precedence. 
3. In our example above, all common values that apply to the application are abstracted into commonValues.yaml and only overrides are specified under the <env>-<region>.yaml file. 


** Misc **

Helm can also be used as a standalone templating engine. You can generate the yaml files with the necessary values under a temporary directory if necessary using the example below.

```
helm template . -f commonValues.yaml -f dev-us-east-1.yaml --output-dir ./tmp
```