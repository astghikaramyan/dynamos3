package com.xyz.offer.sync.search.util;

import java.util.List;
import java.util.Optional;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.javers.core.Javers;
import org.javers.core.JaversBuilder;
import org.javers.core.diff.Change;
import org.javers.core.diff.Diff;
import org.javers.core.diff.changetype.NewObject;
import org.javers.core.diff.changetype.ValueChange;
import org.javers.core.diff.changetype.container.ContainerElementChange;
import org.javers.core.diff.changetype.container.ElementValueChange;
import org.javers.core.diff.changetype.container.ListChange;
import org.javers.core.diff.changetype.container.ValueAddOrRemove;
import org.javers.core.diff.changetype.container.ValueAdded;
import org.javers.core.metamodel.object.GlobalId;
import org.javers.core.metamodel.object.ValueObjectId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.xyz.offer.sync.search.constant.offerConstants;
import com.xyz.offer.sync.search.model.response.Operation;
import com.xyz.offer.sync.search.model.response.imageDifference;

@Component
public class ImageUtil {

  private static final Logger LOGGER = LoggerFactory.getLogger(ImageUtil.class);

  public boolean validateImages(Object currentImg, Object previoiusImg) {
    if (currentImg == null || previoiusImg == null) {
      return false;
    }
    if (currentImg == previoiusImg) {
      return false;
    }
    return true;
  }

  private String findPath(ValueChange valueChange, String prefixPath) {
    String path = " ";
    GlobalId affectedGlobalId = valueChange.getAffectedGlobalId();
    if (affectedGlobalId instanceof ValueObjectId) {
      ValueObjectId idV = (ValueObjectId) affectedGlobalId;
      if (prefixPath != null) {
        path = idV.getFragment() + "/" + valueChange.getPropertyName();
        path = prefixPath + "/" + path;
      } else {
        path = idV.getFragment() + "/" + valueChange.getPropertyName();
      }
    } else {
      if (prefixPath != null) {
        path = valueChange.getPropertyName();
        path = prefixPath + "/" + path;
      } else {
        path = valueChange.getPropertyName();
      }
    }
    return path;
  }

  private String findPath(ListChange valueChange) {
    String path = " ";
    GlobalId affectedGlobalId = valueChange.getAffectedGlobalId();
    if (affectedGlobalId instanceof ValueObjectId) {
      ValueObjectId idV = (ValueObjectId) affectedGlobalId;
      path = idV.getFragment() + "/" + valueChange.getPropertyName();
    } else {
      path = "/" + valueChange.getPropertyName();
    }
    return path;
  }

  private imageDifference createValueChange(ValueChange valueChange, String prefixPath,
                                            List<imageDifference> imageDifferenceList) {
    imageDifference imageDifference = null;
    String path = findPath(valueChange, prefixPath);
    if (!imageCompareIgnoreTags(path) && !isAlreadyExist(imageDifferenceList, path)) {
      imageDifference = new imageDifference();
      Object oldValue = valueChange.getRight();
      Object newValue = valueChange.getLeft();
      imageDifference.setOp(Operation.REPLACE);
      imageDifference.setPath(path);
      if (newValue != null) {
        imageDifference.setValue(newValue);
      } else {
        imageDifference.setValue(" ");
      }
      if (oldValue != null) {
        imageDifference.setPreviousValue(oldValue);
      } else {
        imageDifference.setPreviousValue(" ");
      }
    }
    return imageDifference;
  }

  public imageDifference createAddedChanges(Object addedObj, String prefixPath,
                                             List<imageDifference> imageDifferenceList) {
    imageDifference imageDifference = null;
    String path = prefixPath;

    if (!imageCompareIgnoreTags(path) && !isAlreadyExist(imageDifferenceList, path)) {
      imageDifference = new imageDifference();
      Object oldValue = StringUtils.EMPTY;
      Object newValue = addedObj;
      imageDifference.setOp(Operation.ADD);
      imageDifference.setPath(path);
      imageDifference.setValue(newValue);
      imageDifference.setPreviousValue(oldValue);
    }
    return imageDifference;
  }

  private boolean isAlreadyExist(List<imageDifference> imageDifferenceList, String path) {
    boolean flag = false;
    for (imageDifference imageDifference : imageDifferenceList) {
      if (imageDifference.getPath().equalsIgnoreCase(path)) {
        flag = true;
        return flag;
      }
    }
    return flag;
  }

  private imageDifference createRemovedChanges(Object addedObj, String prefixPath,
                                               List<imageDifference> imageDifferenceList) {
    imageDifference imageDifference = null;
    String path = prefixPath;
    if (!imageCompareIgnoreTags(path) && !isAlreadyExist(imageDifferenceList, path)) {
      imageDifference = new imageDifference();
      Object oldValue = addedObj;
      Object newValue = StringUtils.EMPTY;
      imageDifference.setOp(Operation.REMOVE);
      imageDifference.setPath(path);
      imageDifference.setValue(newValue);
      imageDifference.setPreviousValue(oldValue);
    }
    return imageDifference;
  }

  private boolean imageCompareIgnoreTags(String path) {
    boolean isIgnore = false;
    for (String ignoreElement : offerConstants.ignoreList) {
      if (path.contains(ignoreElement)) {
        LOGGER.info("Ignore element identified for path= {} , ignoreElement= {}", path, ignoreElement);
        return true;
      }
    }

    return isIgnore;
  }

  public List<imageDifference> prepareImageDifference(Object currentImg,
                                                      Object previoiusImg,
                                                      List<imageDifference> imageDifferenceList, String path) {
    try {
      Javers javers = JaversBuilder.javers().build();
      Diff diff = javers.compare(currentImg, previoiusImg);
      List<Change> changes = diff.getChanges();
      Object addedValue = null;

      if (changes != null && !changes.isEmpty()) {
        List<ValueChange> valueChanges = diff.getChangesByType(ValueChange.class);
        List<ListChange> listChanges = diff.getChangesByType(ListChange.class);
        List<NewObject> newObjectList = diff.getChangesByType(NewObject.class);
        for (NewObject newObject : newObjectList) {
          String listPath = findNewObjectPath(newObject);
          Optional<Object> affectedObject = newObject.getAffectedObject();
          if (affectedObject.isPresent()) {
            imageDifference addedChanges = createAddedChanges(affectedObject.get(), listPath, imageDifferenceList);
            if (addedChanges != null) {
              imageDifferenceList.add(addedChanges);
            }
          }
        }
        for (ValueChange valueChange : valueChanges) {
          imageDifference valueChange1 = createValueChange(valueChange, path, imageDifferenceList);
          if (valueChange1 != null) {
            imageDifferenceList.add(valueChange1);
          }
        }
        for (ListChange listChange : listChanges) {
          String listPath = findPath(listChange);
          List<ContainerElementChange> containerElementChangeList = listChange.getChanges();
          for (ContainerElementChange containerElementChange : containerElementChangeList) {
            ValueAddOrRemove valueAddOrRemove = null;
            ElementValueChange elementValueChange = null;
            ValueAdded valueAdded = null;
            if (containerElementChange instanceof ValueAdded) {
              valueAdded = (ValueAdded) containerElementChange;
              addedValue = valueAdded.getAddedValue();
              imageDifference addedChanges = createAddedChanges(addedValue, listPath, imageDifferenceList);
              if (addedChanges != null) {
                imageDifferenceList.add(addedChanges);
              }
            }
            if (containerElementChange instanceof ValueAddOrRemove) {
              valueAddOrRemove = (ValueAddOrRemove) containerElementChange;
              Object removedObject = valueAddOrRemove.getValue();
              imageDifference addedChanges = createRemovedChanges(removedObject, listPath, imageDifferenceList);
              if (addedChanges != null) {
                imageDifferenceList.add(addedChanges);
              }
            }
            if (containerElementChange instanceof ElementValueChange) {
              elementValueChange = (ElementValueChange) containerElementChange;
              prepareImageDifference(elementValueChange.getLeftValue(),
                  elementValueChange.getRightValue(), imageDifferenceList, listPath);
            }
          }
        }
      }
    } catch (Exception e) {
      LOGGER.error("Exception while comparing the reservations {} ", ExceptionUtils.getStackTrace(e));
      return imageDifferenceList;
    }
    return imageDifferenceList;
  }

  private static String findNewObjectPath(NewObject newObject) {
    String path = null;
    GlobalId affectedGlobalId = newObject.getAffectedGlobalId();
    if (affectedGlobalId instanceof ValueObjectId) {
      ValueObjectId idV = (ValueObjectId) affectedGlobalId;
      path = idV.getFragment();

    }
    return path;
  }
}
