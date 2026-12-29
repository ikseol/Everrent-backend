package com.everrent.items.Image;

import com.everrent.items.item.Item;
import com.everrent.items.item.ItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.UUID;

@Service
public class ItemImageService {

    @Autowired
    private ItemImageRepository itemImageRepository;

    @Autowired
    private ItemRepository itemRepository;

    // 물품 이미지 저장 메소드
    // 컨트롤러에서 물품 id와 물품 이미지 리스트를 받음.
    @Transactional
    public ItemImage saveItemImage(Long itemId, Long ownerId, List<MultipartFile> images) throws IOException {

        // DB에 없는 itemId라면 404 출력
        Item theItem = itemRepository.findById(itemId).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "그런 물건은 없습니다.")
        );

        // DB에 저장된 itemId를 조회해서 현재 로그인 세션의 id와 물품에 등록된 ownerID가 불일치 시 예외 출력
        if (!theItem.getOwnerId().equals(ownerId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "타인의 물건에 이미지를 추가할 수 없습니다.");
        }

        ItemImage savedImage = null;
        int sortOrder = 0;

        for (MultipartFile file : images) {
            // TODO : 업로드 실패한 파일도 일단 저장하고 보는 오류 수정
            // TODO : 잘못된 파일인지 검증하는 로직 구현을 구현하면 자동으로 위 오류도 수정가능

            // file이 비어있는가?
            if (file.isEmpty()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "빈 파일은 업로드가 불가능합니다.");
            }

            // TODO : 이미지가 아닌 파일 거르기

            // TODO : 너무 큰 파일 거르기


            // 파일 저장 경로 설정
            String path = System.getProperty("user.dir")+ "\\src\\main\\resources\\static\\files";
            // UUID를 랜덤으로 생성하는 코드  (중복 방지를 위함)
            UUID uuid = UUID.randomUUID();
            // UUID와 원본 파일 이름을 합쳐서 저장할 파일 이름 생성 (중복 방지)
            String fileName = uuid + "_" + file.getOriginalFilename();

            // DB에 저장할 fileUrl
            String fileUrl = "/files/"+fileName;

            // 파일 저장할 경로를 저장
            File saveFile = new File(path, fileName);

            // 위에서 저장한 파일 경로를 검사해서 만약 존재하지 않는다면 모든 폴더를 생성
            File dir = new File(path);
            if (!dir.exists()) {
                dir.mkdirs(); // 중간 폴더(static, files)까지 없으면 한 번에 생성
            }

            // 지정한 경로에 이미지 파일을 실제로 저장
            file.transferTo(saveFile);

            // 물품 ID, file URL, order Id를 가지고 ItemImage객체를 생성
            savedImage = new ItemImage(itemId, fileUrl, sortOrder);
            // 생성한 객체를 DB에 저장
            itemImageRepository.save(savedImage);

            // 다음 이미지의 sortOrder 지정을 위해 증가 연산 수행
            sortOrder++;
        }

        return savedImage;
    }

    @Transactional
    public String deleteImage(Long itemId, Long ownerId, Integer sortOrder) {
        // DB에 없는 itemId라면 404 출력
        Item theItem = itemRepository.findById(itemId).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "그런 물건은 없습니다.")
        );

        // DB에 저장된 itemId를 조회해서 현재 로그인 세션의 id와 물품에 등록된 ownerID가 불일치 시 예외 출력
        if (!theItem.getOwnerId().equals(ownerId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "타인 이미지를 삭제할 수 없습니다.");
        }

        itemImageRepository.deleteByItemIdAndSortOrder(itemId, sortOrder);

        // 삭제 완료 후 이미지 리스트를 가져와서
        List<ItemImage> imageList = itemImageRepository.findByItemIdOrderBySortOrderAsc(itemId);

        // 각 이미지의 sortOrder를 0번부터 재정렬
        int index = 0;
        for (ItemImage i : imageList) {
            i.changeSortOrder(index);
            index++;
        }

        return "완료";
    }

    @Transactional
    public String changeImageSort(Long itemId, Long ownerId, ItemImageRequestDTO dto) {
        // DB에 없는 itemId라면 404 출력
        Item theItem = itemRepository.findById(itemId).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "그런 물건은 없습니다.")
        );
        // DB에 저장된 itemId를 조회해서 현재 로그인 세션의 id와 물품에 등록된 ownerID가 불일치 시 예외 출력
        if (!theItem.getOwnerId().equals(ownerId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "타인 이미지를 순서를 변경할 수 없습니다.");
        }
        List<ItemImage> images = itemImageRepository.findByItemIdOrderBySortOrderAsc(itemId);

        // 잘못된 이미지 순서가 들어왔는지 검증
        if (dto.getFrom() == null || dto.getTo() == null
                || dto.getFrom() < 0 || dto.getFrom() >= images.size()
                || dto.getTo() < 0 || dto.getTo() >= images.size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "잘못된 이미지 순서입니다.");
        }

        // 이미지 순서 재정렬
        ItemImage target = images.remove((int) dto.getFrom());
        images.add(dto.getTo(), target);
        for (int i = 0; i < images.size(); i++) {
            images.get(i).changeSortOrder(i);
        }
        return "완료";
    }
}
